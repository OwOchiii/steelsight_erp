package orochi.steelsight.ticketing.service;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import orochi.steelsight.attendance.model.CheckIn;
import orochi.steelsight.attendance.model.CheckInCorrection;
import orochi.steelsight.attendance.repository.CheckInCorrectionRepository;
import orochi.steelsight.attendance.repository.CheckInRepository;
import orochi.steelsight.calendar.MonthLocks;
import orochi.steelsight.calendar.SiteCalendar;
import orochi.steelsight.exception.BusinessRuleException;
import orochi.steelsight.exception.NotFoundException;
import orochi.steelsight.identity.model.AppUser;
import orochi.steelsight.identity.repository.AppUserRepository;
import orochi.steelsight.identity.service.AccessPolicy;
import orochi.steelsight.identity.service.Permissions;
import orochi.steelsight.notification.model.NotificationKind;
import orochi.steelsight.notification.service.NotificationService;
import orochi.steelsight.ppe.model.DisputeStatus;
import orochi.steelsight.ppe.model.Violation;
import orochi.steelsight.ppe.repository.ViolationRepository;
import orochi.steelsight.ppe.service.ViolationService;
import orochi.steelsight.scheduling.model.Shift;
import orochi.steelsight.scheduling.repository.ShiftRepository;
import orochi.steelsight.ticketing.model.CategoryCode;
import orochi.steelsight.ticketing.model.Direction;
import orochi.steelsight.ticketing.model.LeaveType;
import orochi.steelsight.ticketing.model.Ticket;
import orochi.steelsight.ticketing.model.TicketCategory;
import orochi.steelsight.ticketing.model.TicketComment;
import orochi.steelsight.ticketing.model.TicketOutcome;
import orochi.steelsight.ticketing.model.TicketStatus;
import orochi.steelsight.ticketing.repository.TicketCategoryRepository;
import orochi.steelsight.ticketing.repository.TicketCommentRepository;
import orochi.steelsight.ticketing.repository.TicketRepository;
import orochi.steelsight.validation.Text;

import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Tickets (SRS UC-12 to UC-18, UC-24, BR-60 to BR-69). Every ticket goes to the Admin queue; an Admin
 * never decides their own. The team leader of the creator can read and comment; an HSE Officer can when
 * the Admin asks for the facts. Each category has its own rules when it is created and when it is decided.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class TicketService {

    static final Duration ATTENDANCE_ERROR_PERIOD = Duration.ofHours(48);
    private static final Set<TicketStatus> UNRESOLVED = EnumSet.of(TicketStatus.OPEN, TicketStatus.IN_PROGRESS);
    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final AccessPolicy access;
    private final TicketRepository tickets;
    private final TicketCategoryRepository categories;
    private final TicketCommentRepository comments;
    private final ViolationRepository violations;
    private final ViolationService violationService;
    private final ShiftRepository shifts;
    private final CheckInRepository checkIns;
    private final CheckInCorrectionRepository corrections;
    private final AppUserRepository users;
    private final NotificationService notifications;
    private final MonthLocks locks;
    private final SiteCalendar calendar;
    private final JdbcTemplate jdbc;

    /**
     * What a new ticket says. The fields after description are filled by category: shiftId for an
     * attendance error and a leave early request, checkInId for a missing check-out, dayFrom and dayTo for
     * a day off request; leaveType for both kinds of time off (SRS 3.2.20).
     */
    public record NewTicket(Long categoryId, String subject, String description, String photoPath, Long shiftId,
                            Long checkInId, Direction direction, OffsetDateTime gateTime, LeaveType leaveType,
                            LocalDate dayFrom, LocalDate dayTo) {

        public static NewTicket other(Long categoryId, String subject, String description) {
            return new NewTicket(categoryId, subject, description, null, null, null, null, null, null, null, null);
        }
    }

    /** BR-68: a day off request covers at most this many days. */
    static final int MAX_DAYS_OFF = 31;

    /** A filter of the Ticket Queue or My Tickets. status null means unresolved. */
    public record QueueFilter(Long categoryId, TicketStatus status) {
    }

    // --- creating ------------------------------------------------------------------------------------

    public Ticket create(Long actorId, Long categoryId, String subject, String description) {
        return create(actorId, NewTicket.other(categoryId, subject, description));
    }

    /** Opens a ticket of one of the six categories; a PPE appeal starts from its violation instead. */
    public Ticket create(Long actorId, NewTicket details) {
        access.require(actorId, Permissions.TICKET_CREATE);
        if (details.categoryId() == null) {
            throw new BusinessRuleException("Choose a category");
        }
        TicketCategory category = categories.findById(details.categoryId())
                .orElseThrow(() -> new NotFoundException("Ticket category", details.categoryId()));
        if (!category.isActive() || category.getCode() == null) {
            throw new BusinessRuleException("Choose a category");
        }
        if (category.is(CategoryCode.PPE_APPEAL)) {
            throw new BusinessRuleException("Open a PPE appeal from the violation itself");
        }
        Ticket ticket = newTicket(actorId, category, details.subject(), details.description());
        ticket.setPhotoPath(details.photoPath());
        switch (category.getCode()) {
            case ATTENDANCE_ERROR -> attendanceError(actorId, ticket, details);
            case MISSING_CHECK_OUT -> missingCheckOut(actorId, ticket, details);
            case LEAVE -> dayOff(actorId, ticket, details);
            case LEAVE_EARLY -> leaveEarly(actorId, ticket, details);
            default -> { }
        }
        return saveNew(ticket);
    }

    /** BR-66: the day, the shift, IN or OUT, the time at the gate and a photo; within 48 hours of the shift end. */
    private void attendanceError(Long actorId, Ticket ticket, NewTicket details) {
        Shift shift = ownShift(actorId, details.shiftId());
        if (details.direction() == null) {
            throw new BusinessRuleException("Choose IN or OUT");
        }
        if (details.gateTime() == null) {
            throw new BusinessRuleException("Enter the time you were at the gate");
        }
        if (details.photoPath() == null) {
            throw new BusinessRuleException("Attach a photo taken at the gate.");
        }
        OffsetDateTime ends = shift.getEndAt().plus(ATTENDANCE_ERROR_PERIOD);
        if (OffsetDateTime.now().isAfter(ends)) {
            throw periodEnded(ends);
        }
        locks.requireOpen(shift.getStartAt());
        ticket.setShift(shift);
        ticket.setDirection(details.direction());
        ticket.setGateTime(details.gateTime());
    }

    /**
     * BR-67: only for a visit flagged Incomplete, within 3 working days of the flag. BR-36: once the Admin has
     * rejected an explanation the flag is kept, so the same visit can't be explained again.
     */
    private void missingCheckOut(Long actorId, Ticket ticket, NewTicket details) {
        if (details.checkInId() == null) {
            throw new BusinessRuleException("Choose the visit to explain");
        }
        CheckIn visit = checkIns.require(details.checkInId());
        if (!visit.getUser().getId().equals(actorId)) {
            throw new AccessDeniedException("This is someone else's visit");
        }
        if (!visit.isIncomplete()) {
            throw new BusinessRuleException("Only a visit with incomplete attendance can be explained");
        }
        OffsetDateTime ends = calendar.deadline(visit.getIncompleteAt(), explanationDays());
        if (OffsetDateTime.now().isAfter(ends)) {
            throw periodEnded(ends);
        }
        if (Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM ticket WHERE check_in_id = ? AND status = 'RESOLVED' AND outcome = 'REJECTED'
                               AND deleted_at IS NULL)""", Boolean.class, visit.getId()))) {
            throw new BusinessRuleException("This missing check-out was already explained and rejected; the shift counts half");
        }
        locks.requireOpen(visit.getCheckInAt());
        ticket.setCheckIn(visit);
        ticket.setShift(visit.getShift());
    }

    /**
     * BR-68: paid or unpaid, from one day to another (at most 31 days), not in the past; when it starts
     * today, today's shift must not have ended. It covers every regular shift of the person on those
     * days, so it has no shift. Two live day off requests of one person can't share a day.
     */
    private void dayOff(Long actorId, Ticket ticket, NewTicket details) {
        if (details.leaveType() == null) {
            throw new BusinessRuleException("Choose paid or unpaid time off");
        }
        LocalDate from = details.dayFrom();
        LocalDate to = details.dayTo();
        if (from == null || to == null || to.isBefore(from)) {
            throw new BusinessRuleException("Enter the first and the last day off; the last day can't be before the first.");
        }
        if (ChronoUnit.DAYS.between(from, to) >= MAX_DAYS_OFF) {
            throw new BusinessRuleException("A day off request covers at most 31 days.");
        }
        LocalDate today = calendar.today();
        boolean todayEnded = from.equals(today) && Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM shift s WHERE s.user_id = ? AND s.kind <> 'OVERTIME' AND s.status <> 'CANCELLED'
                               AND s.start_at >= ? AND s.start_at < ? AND s.end_at <= now())""", Boolean.class,
                actorId, calendar.startOfDay(today), calendar.startOfDay(today.plusDays(1))));
        if (from.isBefore(today) || todayEnded) {
            throw new BusinessRuleException("A day off request must be sent before the shift of the first day ends.");
        }
        Integer overlapping = jdbc.queryForObject("""
                SELECT count(*) FROM ticket t JOIN ticket_category c ON c.id = t.category_id
                WHERE t.created_by = ? AND c.code = 'LEAVE' AND t.deleted_at IS NULL AND t.day_from IS NOT NULL
                  AND (t.status IN ('OPEN', 'IN_PROGRESS') OR (t.status = 'RESOLVED' AND t.outcome = 'APPROVED'))
                  AND t.day_from <= ? AND t.day_to >= ?""", Integer.class, actorId, to, from);
        if (overlapping != null && overlapping > 0) {
            throw new BusinessRuleException("You already have an open request for this. Open it to add more details.");
        }
        ticket.setLeaveType(details.leaveType());
        ticket.setDayFrom(from);
        ticket.setDayTo(to);
    }

    /**
     * BR-77: today's regular shift, sent before the shift ends, on a day no live day off covers; one request per
     * shift, even after a rejection (a cancelled one doesn't count); no clock times. It lets the face scanner
     * check the person out early; approved, the time from the real check-out to the shift end is time off.
     */
    private void leaveEarly(Long actorId, Ticket ticket, NewTicket details) {
        Shift shift = ownShift(actorId, details.shiftId());
        if (details.leaveType() == null) {
            throw new BusinessRuleException("Choose paid or unpaid time off");
        }
        if (shift.isOvertime()) {
            throw new BusinessRuleException("Leaving an overtime shift early needs no request.");
        }
        OffsetDateTime now = OffsetDateTime.now();
        if (!now.isBefore(shift.getEndAt())) {
            throw new BusinessRuleException("A leave early request must be sent before the shift ends.");
        }
        if (calendar.dateOf(shift.getStartAt()).isAfter(calendar.today())) {
            throw new BusinessRuleException("Leave early is for today's shift. For a later day, send a day off request.");
        }
        Integer dayOff = jdbc.queryForObject("""
                SELECT count(*) FROM ticket t JOIN ticket_category c ON c.id = t.category_id
                WHERE t.created_by = ? AND c.code = 'LEAVE' AND t.deleted_at IS NULL AND t.day_from IS NOT NULL
                  AND (t.status IN ('OPEN', 'IN_PROGRESS') OR (t.status = 'RESOLVED' AND t.outcome = 'APPROVED'))
                  AND ? BETWEEN t.day_from AND t.day_to""", Integer.class, actorId, calendar.dateOf(shift.getStartAt()));
        if (dayOff != null && dayOff > 0) {
            throw new BusinessRuleException("You already have a day off request for this day.");
        }
        Integer sent = jdbc.queryForObject("""
                SELECT count(*) FROM ticket t JOIN ticket_category c ON c.id = t.category_id
                WHERE t.shift_id = ? AND c.code = 'LEAVE_EARLY' AND t.status <> 'CANCELLED' AND t.deleted_at IS NULL""",
                Integer.class, shift.getId());
        if (sent != null && sent > 0) {
            throw new BusinessRuleException("A shift can have only one leave early request.");
        }
        ticket.setShift(shift);
        ticket.setLeaveType(details.leaveType());
    }

    /**
     * Appeals a confirmed violation (BR-64): marks it DISPUTED and opens its ticket in one transaction.
     * The points stay deducted until the Admin decides.
     */
    public Ticket openDispute(Long actorId, Long violationId, String subject, String description) {
        return openDispute(actorId, violationId, subject, description, null);
    }

    /** The appeal with an optional photo the worker sends as evidence (a stored name in the ticket album). */
    public Ticket openDispute(Long actorId, Long violationId, String subject, String description, String photoPath) {
        access.require(actorId, Permissions.TICKET_CREATE);
        Violation violation = violations.require(violationId);
        if (!violation.belongsTo(actorId)) {
            throw new AccessDeniedException("You can only appeal your own violation");
        }
        violationService.markAppealed(actorId, violation);
        TicketCategory category = categories.findByCode(CategoryCode.PPE_APPEAL)
                .orElseThrow(() -> new NotFoundException("Ticket category", CategoryCode.PPE_APPEAL));
        String title = subject == null || subject.isBlank()
                ? "Appeal - violation " + WHEN.format(calendar.local(violation.getDetectedAt()))
                : subject;
        Ticket ticket = newTicket(actorId, category, title, description);
        ticket.setViolation(violation);
        ticket.setPhotoPath(photoPath);
        return saveNew(ticket);
    }

    private Ticket saveNew(Ticket ticket) {
        Ticket saved;
        try {
            saved = tickets.saveAndFlush(ticket);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessRuleException("You already have an open request for this. Open it to add more details.");
        }
        List<Long> admins = activeAdmins();
        admins.remove(saved.getCreatedBy().getId());
        notifications.notifyAll(admins, NotificationKind.TICKET_CREATED,
                Map.of("subject", saved.getSubject(), "creator", saved.getCreatedBy().getFullName()), link(saved));
        return saved;
    }

    private Shift ownShift(Long actorId, Long shiftId) {
        if (shiftId == null) {
            throw new BusinessRuleException("Choose the day and shift");
        }
        Shift shift = shifts.require(shiftId);
        if (!shift.getUser().getId().equals(actorId)) {
            throw new AccessDeniedException("This is someone else's shift");
        }
        return shift;
    }

    private BusinessRuleException periodEnded(OffsetDateTime ends) {
        return new BusinessRuleException("The period for this request has ended.");
    }

    private int explanationDays() {
        Integer days = jdbc.queryForObject("SELECT explanation_working_days FROM company_setting", Integer.class);
        return days == null ? 3 : days;
    }

    // --- reading -------------------------------------------------------------------------------------

    /** The categories the ticket queue can be filtered by, for whoever reads the queue (the Admin). */
    @Transactional(readOnly = true)
    public List<TicketCategory> listCategoriesForQueue(Long actorId) {
        access.requireAny(actorId, Permissions.TICKET_READ_HANDLED, Permissions.TICKET_READ_ALL);
        return categories.findAllByActiveTrueOrderByIdAsc().stream()
                .filter(category -> category.getCode() != null && !category.is(CategoryCode.PPE_APPEAL))
                .toList();
    }

    /** The five categories a new ticket can have, without the appeal, which starts from a violation. */
    @Transactional(readOnly = true)
    public List<TicketCategory> listCategoriesForNewTicket(Long actorId) {
        access.require(actorId, Permissions.TICKET_CREATE);
        return categories.findAllByActiveTrueOrderByIdAsc().stream()
                .filter(category -> category.getCode() != null && !category.is(CategoryCode.PPE_APPEAL))
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<TicketCategory> category(CategoryCode code) {
        return categories.findByCode(code);
    }

    /** The live appeal ticket of a violation, if it has one and the actor may read it. */
    @Transactional(readOnly = true)
    public Optional<Ticket> findDispute(Long actorId, Long violationId) {
        return tickets.findByViolationIdAndDeletedAtIsNull(violationId)
                .filter(ticket -> access.canReadTicket(actorId, ticket.getId()));
    }

    @Transactional(readOnly = true)
    public Ticket get(Long actorId, Long ticketId) {
        access.requireCanReadTicket(actorId, ticketId);
        return tickets.require(ticketId);
    }

    @Transactional(readOnly = true)
    public List<Ticket> listOwn(Long actorId) {
        access.require(actorId, Permissions.TICKET_READ_OWN);
        return tickets.findAllByCreatedByIdAndDeletedAtIsNullOrderByCreatedAtDesc(actorId);
    }

    @Transactional(readOnly = true)
    public Page<Ticket> listOwn(Long actorId, Pageable page) {
        return listOwn(actorId, null, page);
    }

    /** SRS 3.2.21. status null shows every status. */
    @Transactional(readOnly = true)
    public Page<Ticket> listOwn(Long actorId, TicketStatus status, Pageable page) {
        access.require(actorId, Permissions.TICKET_READ_OWN);
        Specification<Ticket> spec = live().and((root, query, cb) -> cb.equal(root.get("createdBy").get("id"), actorId));
        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        return tickets.findAll(spec, PageRequest.of(page.getPageNumber(), page.getPageSize(), Sort.by("createdAt", "id").descending()));
    }

    /** Tickets opened by the team the actor leads, which they may read and comment on (SRS BR-61). */
    @Transactional(readOnly = true)
    public Page<Ticket> listTeam(Long actorId, Pageable page) {
        access.require(actorId, Permissions.TICKET_READ_TEAM);
        return tickets.findTeamTickets(actorId, page);
    }

    @Transactional(readOnly = true)
    public List<Ticket> listHandled(Long actorId) {
        access.require(actorId, Permissions.TICKET_READ_HANDLED);
        return tickets.findAllByHandlerRoleId(users.require(actorId).getRole().getId());
    }

    @Transactional(readOnly = true)
    public List<Ticket> listAll(Long actorId) {
        access.require(actorId, Permissions.TICKET_READ_ALL);
        return tickets.findAllByDeletedAtIsNull();
    }

    public Page<Ticket> listQueue(Long actorId, boolean resolved, Pageable page) {
        return listQueue(actorId, new QueueFilter(null, resolved ? TicketStatus.RESOLVED : null), page);
    }

    public Page<Ticket> listQueue(Long actorId, boolean resolved, boolean everyCategory, Pageable page) {
        return listQueue(actorId, resolved, page);
    }

    /**
     * SRS 3.2.22: the Admin queue. Unresolved tickets come oldest first, because they have waited
     * longest; resolved and cancelled ones newest first.
     */
    @Transactional(readOnly = true)
    public Page<Ticket> listQueue(Long actorId, QueueFilter filter, Pageable page) {
        access.requireAny(actorId, Permissions.TICKET_READ_HANDLED, Permissions.TICKET_READ_ALL);
        Specification<Ticket> spec = live();
        Sort sort;
        if (filter.status() == null) {
            spec = spec.and((root, query, cb) -> root.get("status").in(UNRESOLVED));
            sort = Sort.by("createdAt", "id");
        } else {
            TicketStatus status = filter.status();
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
            sort = status == TicketStatus.RESOLVED ? Sort.by("resolvedAt", "id").descending() : Sort.by("createdAt", "id").descending();
        }
        if (filter.categoryId() != null) {
            Long category = filter.categoryId();
            spec = spec.and((root, query, cb) -> cb.equal(root.get("category").get("id"), category));
        }
        if (!access.has(actorId, Permissions.TICKET_READ_ALL)) {
            Long roleId = users.require(actorId).getRole().getId();
            spec = spec.and((root, query, cb) -> cb.equal(root.get("category").get("handlerRole").get("id"), roleId));
        }
        return tickets.findAll(spec, PageRequest.of(page.getPageNumber(), page.getPageSize(), sort));
    }

    /** Unresolved tickets in the actor's queue. */
    @Transactional(readOnly = true)
    public long countUnresolvedInQueue(Long actorId) {
        access.requireAny(actorId, Permissions.TICKET_READ_HANDLED, Permissions.TICKET_READ_ALL);
        Long roleId = users.require(actorId).getRole().getId();
        return tickets.countByCategoryHandlerRoleIdAndStatusInAndDeletedAtIsNull(roleId, UNRESOLVED);
    }

    /** BR-69: working days since the ticket was created; red after 3. */
    public int ageInWorkingDays(Ticket ticket) {
        return calendar.workingDaysBetween(calendar.dateOf(ticket.getCreatedAt()), calendar.today());
    }

    @Transactional(readOnly = true)
    public boolean canHandle(Long actorId, Long ticketId) {
        return access.canUpdateTicket(actorId, ticketId);
    }

    @Transactional(readOnly = true)
    public boolean canComment(Long actorId, Long ticketId) {
        return access.canCommentTicket(actorId, ticketId);
    }

    /** Active Admins who can work on this ticket: never its creator (SRS UC-24 EX-01). */
    @Transactional(readOnly = true)
    public List<AppUser> listPossibleAssignees(Long actorId, Long ticketId) {
        access.requireCanUpdateTicket(actorId, ticketId);
        return users.findActiveByRole(tickets.require(ticketId).getCategory().getHandlerRole().getId()).stream()
                .filter(candidate -> access.canUpdateTicket(candidate.getId(), ticketId))
                .toList();
    }

    /** An HSE Officer the Admin may ask, and why they come first. */
    public record HseChoice(AppUser officer, boolean onDuty, boolean confirmed) {
    }

    /**
     * The HSE Officers the Admin may ask for the facts of a PPE appeal (SRS 3.2.22 #4). Those on duty at the
     * detection time come first, then the officer who confirmed the violation. Other tickets ask nobody.
     */
    @Transactional(readOnly = true)
    public List<HseChoice> listHseToAsk(Long actorId, Long ticketId) {
        access.requireCanUpdateTicket(actorId, ticketId);
        Ticket ticket = tickets.require(ticketId);
        if (!asksHse(ticket)) {
            return List.of();
        }
        OffsetDateTime at = ticket.getViolation() != null ? ticket.getViolation().getDetectedAt()
                : ticket.getGateTime() != null ? ticket.getGateTime()
                : ticket.getShift() != null ? ticket.getShift().getStartAt() : ticket.getCreatedAt();
        Long reviewer = ticket.getViolation() != null && ticket.getViolation().getReviewedBy() != null
                ? ticket.getViolation().getReviewedBy().getId() : null;
        List<Object[]> rows = jdbc.query("""
                SELECT u.id,
                       EXISTS (SELECT 1 FROM shift s WHERE s.user_id = u.id AND s.status <> 'CANCELLED'
                               AND ? >= s.start_at AND ? < s.end_at) AS on_duty,
                       u.id = ? AS confirmed
                FROM app_user u JOIN role r ON r.id = u.role_id
                WHERE r.role_name = 'HSE_OFFICER' AND u.is_active AND u.deleted_at IS NULL
                ORDER BY on_duty DESC, confirmed DESC NULLS LAST, u.full_name, u.id""",
                (row, n) -> new Object[]{row.getLong(1), row.getBoolean(2), row.getBoolean(3)}, at, at, reviewer);
        java.util.Map<Long, AppUser> found = users.findAllById(rows.stream().map(row -> (Long) row[0]).toList()).stream()
                .collect(java.util.stream.Collectors.toMap(AppUser::getId, u -> u));
        return rows.stream().map(row -> new HseChoice(found.get((Long) row[0]), (Boolean) row[1], (Boolean) row[2])).toList();
    }

    @Transactional(readOnly = true)
    public List<AppUser> listParticipants(Long actorId, Long ticketId) {
        access.requireCanReadTicket(actorId, ticketId);
        return users.findAllById(jdbc.queryForList(
                "SELECT user_id FROM ticket_participant WHERE ticket_id = ? ORDER BY asked_at", Long.class, ticketId));
    }

    @Transactional(readOnly = true)
    public List<TicketComment> listComments(Long actorId, Long ticketId) {
        access.requireCanReadTicket(actorId, ticketId);
        return comments.findAllByTicketIdOrderByCreatedAtAsc(ticketId);
    }

    // --- handling ------------------------------------------------------------------------------------

    /** "Take": IN_PROGRESS with this Admin, or another Admin who can handle it. */
    public Ticket assign(Long actorId, Long ticketId, Long assigneeId) {
        access.requireCanUpdateTicket(actorId, ticketId);
        if (assigneeId == null || !access.canUpdateTicket(assigneeId, ticketId)) {
            throw new BusinessRuleException("That user cannot handle this ticket");
        }
        Ticket ticket = open(ticketId);
        ticket.assignTo(users.require(assigneeId));
        return tickets.saveAndFlush(ticket);
    }

    /** SRS 3.2.22 #4: the asked HSE Officer receives a notice and may comment. */
    public void askHse(Long actorId, Long ticketId, Long officerId) {
        access.requireCanUpdateTicket(actorId, ticketId);
        Ticket ticket = open(ticketId);
        requireHseFacts(ticket);
        boolean isHse = officerId != null && listHseToAsk(actorId, ticketId).stream().anyMatch(c -> c.officer().getId().equals(officerId));
        if (!isHse) {
            throw new BusinessRuleException("Choose an HSE Officer");
        }
        jdbc.update("""
                INSERT INTO ticket_participant (ticket_id, user_id, asked_by) VALUES (?, ?, ?)
                ON CONFLICT (ticket_id, user_id) DO NOTHING""", ticketId, officerId, actorId);
        notifications.notify(officerId, NotificationKind.ASKED_FOR_FACTS, Map.of("subject", ticket.getSubject()), link(ticket));
    }

    /** What the HSE Officer of that shift said, written by the Admin (10 to 1,000 characters). */
    public Ticket saveHseFacts(Long actorId, Long ticketId, String facts) {
        access.requireCanUpdateTicket(actorId, ticketId);
        Ticket ticket = open(ticketId);
        requireHseFacts(ticket);
        ticket.setHseFacts(Text.sized("The HSE facts", facts, 10, 1000));
        return tickets.saveAndFlush(ticket);
    }

    /**
     * Decides a request: Approve or Reject (SRS 3.2.22). Approving a missing check-out sets the
     * check-out to the shift end and removes the flag; approving time off makes it count as paid or unpaid time off.
     * An attendance error is approved from the Attendance Form, which corrects the visit with this ticket.
     */
    public Ticket decide(Long actorId, Long ticketId, TicketOutcome outcome, String note) {
        access.requireCanUpdateTicket(actorId, ticketId);
        Ticket ticket = open(ticketId);
        if (ticket.isAppeal()) {
            throw new BusinessRuleException("Resolve a PPE dispute by deciding its violation");
        }
        if (outcome != TicketOutcome.APPROVED && outcome != TicketOutcome.REJECTED) {
            throw new BusinessRuleException("A request is approved or rejected");
        }
        String decisionNote = note(note);
        CategoryCode code = ticket.getCategory().getCode();
        if (outcome == TicketOutcome.APPROVED && code != null) {
            switch (code) {
                case ATTENDANCE_ERROR -> throw new BusinessRuleException("Approve an attendance error by correcting the attendance");
                case MISSING_CHECK_OUT -> approveMissingCheckOut(actorId, ticket);
                case LEAVE -> requireDaysOpen(ticket);
                case LEAVE_EARLY -> locks.requireOpen(ticket.getShift().getStartAt());
                default -> { }
            }
        }
        return finish(actorId, ticket, outcome, decisionNote);
    }

    /** A day off can be approved only while every month it touches is open; an older one by its shift. */
    private void requireDaysOpen(Ticket ticket) {
        if (ticket.getDayFrom() == null) {
            locks.requireOpen(ticket.getShift().getStartAt());
            return;
        }
        for (YearMonth month = YearMonth.from(ticket.getDayFrom()); !month.isAfter(YearMonth.from(ticket.getDayTo()));
             month = month.plusMonths(1)) {
            LocalDate day = month.atDay(1).isBefore(ticket.getDayFrom()) ? ticket.getDayFrom() : month.atDay(1);
            locks.requireOpen(calendar.startOfDay(day));
        }
    }

    /** Called by the Attendance Form after it saved the correction an attendance error asked for. */
    public Ticket approveAttendanceError(Long actorId, Long ticketId, String note) {
        access.requireCanUpdateTicket(actorId, ticketId);
        Ticket ticket = open(ticketId);
        if (!ticket.getCategory().is(CategoryCode.ATTENDANCE_ERROR)) {
            throw new BusinessRuleException("This ticket is not an attendance error");
        }
        return finish(actorId, ticket, TicketOutcome.APPROVED, note(note == null || note.isBlank() ? ticket.getDecisionNote() : note));
    }

    /** Saves the decision note before the Attendance Form opens, so the form can resolve the ticket. */
    public Ticket prepareAttendanceApproval(Long actorId, Long ticketId, String note) {
        access.requireCanUpdateTicket(actorId, ticketId);
        Ticket ticket = open(ticketId);
        ticket.setDecisionNote(note(note));
        if (ticket.getStatus() == TicketStatus.OPEN) {
            ticket.assignTo(users.require(actorId));
        }
        return tickets.saveAndFlush(ticket);
    }

    /**
     * Decides an appeal (BR-65): the HSE facts and a note are required. UPHELD keeps the points;
     * OVERTURNED gives them back, and with a named person the violation goes back to the queue for them.
     */
    public Violation decideAppeal(Long actorId, Long violationId, DisputeStatus decision, String hseFacts, String note,
                                  Long rightPersonId) {
        Ticket ticket = tickets.findByViolationIdAndDeletedAtIsNull(violationId)
                .orElseThrow(() -> new NotFoundException("Appeal of violation", violationId));
        access.requireCanUpdateTicket(actorId, ticket.getId());
        open(ticket.getId());
        if (hseFacts != null && !hseFacts.isBlank()) {
            ticket.setHseFacts(Text.sized("The HSE facts", hseFacts, 10, 1000));
        }
        requireFacts(ticket);
        String decisionNote = note(note);
        Violation violation = violationService.decideAppeal(actorId, violations.require(violationId), decision, rightPersonId);
        finish(actorId, ticket, decision == DisputeStatus.UPHELD ? TicketOutcome.UPHELD : TicketOutcome.OVERTURNED, decisionNote);
        return violation;
    }

    /** The note an appeal gets when the month lock overturns it. */
    public static final String LOCK_OVERTURN_NOTE =
            "Not decided before the month lock, so the appeal is overturned and the 5 points are given back.";

    /**
     * BR-64, BR-70: an appeal still undecided when its month is locked is overturned, so the points come back
     * before the score is frozen; the violation never stays DISPUTED. Called by the month-lock job just before
     * the lock. The single Admin is recorded as the decider, because the decision was theirs to make in time.
     *
     * @param from start of the month, site time
     * @param to   start of the next month, site time
     * @return how many appeals were overturned
     */
    public int overturnUndecidedAppeals(OffsetDateTime from, OffsetDateTime to) {
        List<Long> ids = jdbc.queryForList("""
                SELECT t.id FROM ticket t JOIN violation v ON v.id = t.violation_id
                WHERE t.status IN ('OPEN', 'IN_PROGRESS') AND t.deleted_at IS NULL
                  AND v.dispute_status = 'DISPUTED' AND v.detected_at >= ? AND v.detected_at < ?
                ORDER BY t.id""", Long.class, from, to);
        if (ids.isEmpty()) {
            return 0;
        }
        List<Long> admins = activeAdmins();
        if (admins.isEmpty()) {
            throw new IllegalStateException("No active Admin to record the overturned appeals");
        }
        AppUser admin = users.require(admins.get(0));
        OffsetDateTime now = OffsetDateTime.now();
        for (Long id : ids) {
            Ticket ticket = tickets.require(id);
            Violation violation = ticket.getViolation();
            violation.recordAppealDecision(DisputeStatus.OVERTURNED, admin, now);
            violations.saveAndFlush(violation);
            finish(admin.getId(), ticket, TicketOutcome.OVERTURNED, LOCK_OVERTURN_NOTE);
        }
        return ids.size();
    }

    /** The creator withdraws a ticket that is still OPEN (BR-62). An appeal's violation is no longer disputed. */
    public Ticket cancel(Long actorId, Long ticketId) {
        Ticket ticket = tickets.require(ticketId);
        if (!ticket.getCreatedBy().getId().equals(actorId)) {
            throw new AccessDeniedException("Only the person who opened a ticket can cancel it");
        }
        if (ticket.getStatus() != TicketStatus.OPEN) {
            throw new BusinessRuleException("Only an open ticket can be cancelled");
        }
        if (ticket.getViolation() != null && ticket.getViolation().isDisputed()) {
            ticket.getViolation().setDisputeStatus(DisputeStatus.NONE);
        }
        ticket.cancel(OffsetDateTime.now());
        return tickets.saveAndFlush(ticket);
    }

    /** Kept for the old resolve form: Other tickets resolve as APPROVED. */
    public Ticket resolve(Long actorId, Long ticketId) {
        return resolve(actorId, ticketId, null);
    }

    public Ticket resolve(Long actorId, Long ticketId, String note) {
        access.requireCanUpdateTicket(actorId, ticketId);
        Ticket ticket = open(ticketId);
        if (ticket.isDispute()) {
            throw new BusinessRuleException("Resolve a PPE dispute by deciding its violation");
        }
        String outcome = Text.optional("A note", note, 500);
        AppUser resolver = users.require(actorId);
        ticket.decide(ticket.getCategory().getCode() == null ? null : TicketOutcome.APPROVED, outcome, resolver, OffsetDateTime.now());
        if (outcome != null) {
            comments.save(TicketComment.on(ticket, resolver, outcome));
        }
        Ticket saved = tickets.saveAndFlush(ticket);
        tellDecided(saved);
        return saved;
    }

    public TicketComment addComment(Long actorId, Long ticketId, String body) {
        access.requireCanCommentTicket(actorId, ticketId);
        Ticket ticket = tickets.require(ticketId);
        if (!ticket.isUnresolved()) {
            throw new BusinessRuleException("This ticket is already resolved");
        }
        TicketComment comment = comments.save(TicketComment.on(ticket, users.require(actorId),
                Text.required("A comment", body, 1000)));
        Set<Long> told = new LinkedHashSet<>();
        told.add(ticket.getCreatedBy().getId());
        if (ticket.getAssignee() != null) {
            told.add(ticket.getAssignee().getId());
        }
        told.addAll(jdbc.queryForList("SELECT user_id FROM ticket_participant WHERE ticket_id = ?", Long.class, ticketId));
        told.remove(actorId);
        notifications.notifyAll(told, NotificationKind.TICKET_COMMENT,
                Map.of("subject", ticket.getSubject(), "author", comment.getAuthor().getFullName()), link(ticket));
        return comment;
    }

    public void softDelete(Long actorId, Long ticketId) {
        access.requireCanDeleteTicket(actorId, ticketId);
        Ticket ticket = tickets.require(ticketId);
        Violation violation = ticket.getViolation();
        if (violation != null && violation.getDisputeStatus() == DisputeStatus.DISPUTED) {
            throw new BusinessRuleException("Decide the dispute before deleting its ticket");
        }
        ticket.setDeletedAt(OffsetDateTime.now());
    }

    // --- helpers -------------------------------------------------------------------------------------

    private void approveMissingCheckOut(Long actorId, Ticket ticket) {
        CheckIn visit = ticket.getCheckIn();
        Shift shift = visit.getShift();
        if (shift == null) {
            throw new BusinessRuleException("This visit has no shift, so correct it on the Attendance Form");
        }
        locks.requireOpen(visit.getCheckInAt());
        OffsetDateTime checkOut = leaveEarlySentAt(shift, visit.getCheckInAt()).orElse(shift.getEndAt());
        AppUser admin = users.require(actorId);
        CheckInCorrection correction = CheckInCorrection.of(visit, admin, visit.getCheckInAt(), checkOut,
                "Missing check-out explained in a ticket");
        correction.setTicket(ticket);
        if (!checkOut.isAfter(visit.getCheckInAt())) {
            throw new BusinessRuleException("Check-out must be after check-in");
        }
        visit.setCheckOutAt(checkOut);
        visit.setAutoClosed(false);
        visit.clearIncomplete();
        checkIns.saveAndFlush(visit);
        corrections.save(correction);
    }

    /**
     * BR-67, BR-77: when the person sent a leave early request for the shift after checking in, the time it was
     * sent is the latest moment they are known to be leaving, so an explained missing check-out is set there
     * instead of at the shift end. A cancelled request doesn't count.
     */
    private Optional<OffsetDateTime> leaveEarlySentAt(Shift shift, OffsetDateTime checkIn) {
        return jdbc.query("""
                SELECT min(t.created_at) FROM ticket t JOIN ticket_category c ON c.id = t.category_id
                WHERE t.shift_id = ? AND c.code = 'LEAVE_EARLY' AND t.status <> 'CANCELLED' AND t.deleted_at IS NULL
                  AND t.created_at > ? AND t.created_at < ?""",
                (row, n) -> row.getObject(1, OffsetDateTime.class), shift.getId(), checkIn, shift.getEndAt())
                .stream().filter(java.util.Objects::nonNull).findFirst();
    }

    private Ticket finish(Long actorId, Ticket ticket, TicketOutcome outcome, String note) {
        AppUser admin = users.require(actorId);
        ticket.decide(outcome, note, admin, OffsetDateTime.now());
        comments.save(TicketComment.on(ticket, admin, note));
        Ticket saved = tickets.saveAndFlush(ticket);
        tellDecided(saved);
        return saved;
    }

    private void tellDecided(Ticket ticket) {
        Map<String, Object> params = new java.util.HashMap<>();
        params.put("subject", ticket.getSubject());
        params.put("outcome", ticket.getOutcome() == null ? "RESOLVED" : ticket.getOutcome().name());
        notifications.notify(ticket.getCreatedBy().getId(), NotificationKind.TICKET_DECIDED, params, link(ticket));
    }

    /**
     * The HSE Officer of that shift gives the facts of a PPE appeal only. An attendance error is settled by the
     * Admin from the photo and the gate log alone (SRS 1.2.9), so it asks no HSE Officer.
     */
    private static boolean asksHse(Ticket ticket) {
        return ticket.isAppeal();
    }

    private static void requireHseFacts(Ticket ticket) {
        if (!asksHse(ticket)) {
            throw new BusinessRuleException("Only a PPE appeal asks an HSE Officer for the facts");
        }
    }

    /** BR-65: an appeal is decided only with the HSE facts. */
    private void requireFacts(Ticket ticket) {
        if (ticket.getHseFacts() == null || ticket.getHseFacts().isBlank()) {
            throw new BusinessRuleException("Write what the HSE Officer of that shift said (10 to 1,000 characters)");
        }
    }

    /** MSG47: a decision needs a note of 10 to 500 characters for the employee. */
    private String note(String note) {
        String text = note == null ? "" : note.strip();
        if (text.length() < 10 || text.length() > 500) {
            throw new BusinessRuleException("Write a note for the employee (10 to 500 characters).");
        }
        return text;
    }

    private Ticket newTicket(Long actorId, TicketCategory category, String subject, String description) {
        Ticket ticket = new Ticket();
        ticket.setCategory(category);
        ticket.setSubject(Text.sized("A subject", subject, 5, 100));
        ticket.setDescription(Text.sized("The details", description, 10, 2000));
        ticket.setCreatedBy(users.require(actorId));
        return ticket;
    }

    private Ticket open(Long ticketId) {
        Ticket ticket = tickets.require(ticketId);
        if (!ticket.isUnresolved()) {
            throw new BusinessRuleException("This ticket is already resolved");
        }
        return ticket;
    }

    private List<Long> activeAdmins() {
        return new java.util.ArrayList<>(jdbc.queryForList("""
                SELECT u.id FROM app_user u JOIN role r ON r.id = u.role_id
                WHERE r.role_name = 'ADMIN' AND u.is_active AND u.deleted_at IS NULL ORDER BY u.id""", Long.class));
    }

    private Specification<Ticket> live() {
        return (root, query, cb) -> cb.isNull(root.get("deletedAt"));
    }

    private static String link(Ticket ticket) {
        return "/tickets/" + ticket.getId();
    }
}
