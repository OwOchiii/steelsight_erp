package orochi.steelsight;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import orochi.steelsight.attendance.service.AttendanceCalculator;
import orochi.steelsight.attendance.service.ShiftAttendance;
import orochi.steelsight.calendar.SiteCalendar;
import orochi.steelsight.exception.BusinessRuleException;
import orochi.steelsight.ppe.model.DisputeStatus;
import orochi.steelsight.ppe.service.ViolationService;
import orochi.steelsight.ppe.repository.ViolationRepository;
import orochi.steelsight.jobs.SiteJobs;
import orochi.steelsight.ticketing.model.Direction;
import orochi.steelsight.ticketing.model.LeaveType;
import orochi.steelsight.ticketing.model.Ticket;
import orochi.steelsight.ticketing.model.TicketOutcome;
import orochi.steelsight.ticketing.service.TicketService;
import orochi.steelsight.ticketing.service.TicketService.NewTicket;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * SRS workflows 1.2.8 to 1.2.13 and the ticket rules BR-61 to BR-69 (MSG38 to MSG47): appeals, attendance
 * errors, missing check-out explanations, day off and leave early requests, cancel, Ask HSE Officer.
 */
@SpringBootTest(properties = "steelsight.storage.dir=target/test-uploads")
@AutoConfigureMockMvc
@Import(TestDatabase.class)
@Transactional
class SrsTicketRulesTest extends PageTestSupport {

    static final String FACTS = "The officer on duty saw him at the gate at 07:02.";
    static final String NOTE = "Checked with the gate log and the officer.";

    @Autowired TicketService tickets;
    @Autowired ViolationService violations;
    @Autowired AttendanceCalculator calculator;
    @Autowired ViolationRepository violationRows;
    @Autowired SiteJobs jobs;
    @Autowired SiteCalendar siteCalendar;

    Long worker;
    Long rightPerson;
    Long hse;
    Long otherHse;
    Long admin;
    Long otherAdmin;
    Long zone;
    Long camera;

    @BeforeEach
    void seed() {
        worker = userWithRole("ST-W1", "Wanda Worker", "WORKER");
        rightPerson = userWithRole("ST-W2", "Rita Right", "WORKER");
        hse = userWithRole("ST-H1", "Hoa Officer", "HSE_OFFICER");
        otherHse = userWithRole("ST-H2", "Hung Officer", "HSE_OFFICER");
        admin = userWithRole("ST-A1", "An Admin", "ADMIN");
        otherAdmin = userWithRole("ST-A2", "Bao Admin", "ADMIN");
        zone = zone("Ticket zone");
        camera = camera("ST-CAM", zone);
    }

    // --- appeals (BR-64, BR-65) ----------------------------------------------------------------

    @Test
    void br64_anAppealWithinThreeWorkingDaysDisputesTheViolationAndKeepsThePoints() {
        Long id = violation(worker, camera, "NO_VEST");

        tickets.openDispute(worker, id, null, "I wore my vest the whole time");

        assertThat(textColumn("SELECT dispute_status FROM violation WHERE id = ?", id)).isEqualTo("DISPUTED");
        assertThat(score(worker)).as("the points stay until the decision").isEqualTo(95);
    }

    @Test
    void msg38_anAppealAfterThreeWorkingDaysIsRefused() {
        Long id = violation(worker, camera, "NO_VEST");
        jdbc.update("UPDATE violation SET reviewed_at = now() - interval '8 days' WHERE id = ?", id);

        assertThatThrownBy(() -> tickets.openDispute(worker, id, null, "I wore my vest the whole time"))
                .isInstanceOf(BusinessRuleException.class).hasMessage("The appeal period has ended.");
    }

    @Test
    void br64_anAppealOfALockedMonthIsRefused() {
        Long id = jdbc.queryForObject("""
                INSERT INTO violation (camera_id, violation_type, detected_at, snapshot_path)
                VALUES (?, 'NO_VEST', timestamptz '2026-09-10 09:00+07', 'e.jpg') RETURNING id""", Long.class, camera);
        confirmFor(id, worker);
        jdbc.update("INSERT INTO month_lock (month) VALUES ('2026-09-01')");

        assertThatThrownBy(() -> tickets.openDispute(worker, id, null, "I wore my vest the whole time"))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("locked");
    }

    /** BR-64, BR-70: the appeal deadline is 3 working days after the confirmation, but never after the month lock. */
    @Test
    void br64_theAppealDeadlineNeverPassesTheMonthLock() {
        // December 2026 locks on Saturday 02/01/2027 at 23:59.
        Long early = monthEndViolation("2026-12-28 10:00+07");
        Long late = monthEndViolation("2026-12-31 10:00+07");

        assertThat(violations.appealDeadline(violationRows.findById(early).orElseThrow()).toInstant())
                .as("Mon 28/12 + 3 working days, before the lock")
                .isEqualTo(OffsetDateTime.parse("2026-12-31T23:59+07:00").toInstant());
        assertThat(violations.appealDeadline(violationRows.findById(late).orElseThrow()).toInstant())
                .as("Thu 31/12 + 3 working days would be Mon 04/01; the lock comes first")
                .isEqualTo(OffsetDateTime.parse("2027-01-02T23:59+07:00").toInstant());
    }

    /** BR-64, BR-70: an appeal still undecided at the month lock is overturned and the points come back. */
    @Test
    void br70_anAppealUndecidedAtTheLockIsOverturnedBeforeTheScoreIsFrozen() {
        Long undecided = violation(worker, camera, "NO_VEST");
        Long ticket = tickets.openDispute(worker, undecided, null, "I wore my vest the whole time").getId();
        Long decided = violation(worker, camera, "NO_HARD_HAT");
        tickets.openDispute(worker, decided, null, "I wore my hard hat the whole time");
        tickets.decideAppeal(admin, decided, DisputeStatus.UPHELD, FACTS, NOTE, null);
        flush();
        assertThat(score(worker)).isEqualTo(90);

        assertThat(jobs.lock(YearMonth.now(ZoneId.of("Asia/Ho_Chi_Minh")))).startsWith("overturned=1 ");
        flush();

        assertThat(textColumn("SELECT dispute_status FROM violation WHERE id = ?", undecided)).isEqualTo("OVERTURNED");
        assertThat(textColumn("""
                SELECT r.role_name FROM violation v JOIN app_user u ON u.id = v.appeal_decided_by JOIN role r ON r.id = u.role_id
                WHERE v.id = ?""", undecided)).as("the Admin is recorded as the decider").isEqualTo("ADMIN");
        assertThat(textColumn("SELECT dispute_status FROM violation WHERE id = ?", decided)).as("decided in time: unchanged").isEqualTo("UPHELD");
        assertThat(textColumn("SELECT status || '/' || outcome FROM ticket WHERE id = ?", ticket)).isEqualTo("RESOLVED/OVERTURNED");
        assertThat(textColumn("SELECT decision_note FROM ticket WHERE id = ?", ticket)).isEqualTo(TicketService.LOCK_OVERTURN_NOTE);
        assertThat(jdbc.queryForObject("SELECT score FROM monthly_score WHERE user_id = ?", Integer.class, worker))
                .as("only the upheld violation counts in the frozen score").isEqualTo(95);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM notification WHERE user_id = ? AND kind = 'TICKET_DECIDED'", Integer.class, worker))
                .isEqualTo(2);
    }

    @Test
    void theAppealDecisionFormWarnsOfTheMonthLock() throws Exception {
        Long id = violation(worker, camera, "NO_VEST");
        tickets.openDispute(worker, id, null, "I wore my vest the whole time");

        mvc.perform(get("/violations/" + id).with(as(admin)))
                .andExpect(content().string(containsString("Decide before the month lock on")));
    }

    @Test
    void msg39_aViolationIsAppealedOnlyOnce() {
        Long id = violation(worker, camera, "NO_VEST");
        Ticket first = tickets.openDispute(worker, id, null, "I wore my vest the whole time");
        tickets.decideAppeal(admin, id, DisputeStatus.UPHELD, FACTS, NOTE, null);

        assertThatThrownBy(() -> tickets.openDispute(worker, id, null, "Again, I wore my vest"))
                .isInstanceOf(BusinessRuleException.class).hasMessage("This violation has already been appealed.");
        assertThat(first.getOutcome()).isEqualTo(TicketOutcome.UPHELD);
    }

    @Test
    void br65_upheldKeepsThePointsAndOverturnedGivesThemBack() {
        Long upheld = violation(worker, camera, "NO_VEST");
        tickets.openDispute(worker, upheld, null, "I wore my vest the whole time");
        tickets.decideAppeal(admin, upheld, DisputeStatus.UPHELD, FACTS, NOTE, null);
        assertThat(score(worker)).isEqualTo(95);

        Long overturned = violation(worker, camera, "NO_HARD_HAT");
        tickets.openDispute(worker, overturned, null, "I wore my hard hat the whole time");
        tickets.decideAppeal(admin, overturned, DisputeStatus.OVERTURNED, FACTS, NOTE, null);
        assertThat(score(worker)).isEqualTo(95);
    }

    /** BR-65: overturned with the right person named, the violation goes back to the queue for them. */
    @Test
    void br65_overturnedWithTheRightPersonGoesBackToTheQueueForThem() {
        Long id = violation(worker, camera, "NO_VEST");
        tickets.openDispute(worker, id, null, "That was Rita, not me");

        tickets.decideAppeal(admin, id, DisputeStatus.OVERTURNED, FACTS, NOTE, rightPerson);
        flush();

        assertThat(textColumn("SELECT review_status FROM violation WHERE id = ?", id)).isEqualTo("PENDING_REVIEW");
        assertThat(jdbc.queryForObject("SELECT suggested_user_id FROM violation WHERE id = ?", Long.class, id)).isEqualTo(rightPerson);
        assertThat(jdbc.queryForObject("SELECT user_id FROM violation WHERE id = ?", Long.class, id)).isNull();
        assertThat(score(worker)).isEqualTo(100);
    }

    @Test
    void br65_msg47_anAppealDecisionNeedsTheHseFactsAndANote() {
        Long id = violation(worker, camera, "NO_VEST");
        tickets.openDispute(worker, id, null, "I wore my vest the whole time");

        assertThatThrownBy(() -> tickets.decideAppeal(admin, id, DisputeStatus.UPHELD, null, NOTE, null))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("HSE Officer of that shift");
        assertThatThrownBy(() -> tickets.decideAppeal(admin, id, DisputeStatus.UPHELD, FACTS, "short", null))
                .isInstanceOf(BusinessRuleException.class).hasMessage("Write a note for the employee (10 to 500 characters).");
    }

    // --- attendance error (BR-66) --------------------------------------------------------------

    @Test
    void msg41_anAttendanceErrorNeedsAPhotoOfTheGateScreen() {
        Long shift = pastShift(worker, 1);

        assertThatThrownBy(() -> tickets.create(worker, attendanceError(shift, null)))
                .isInstanceOf(BusinessRuleException.class).hasMessage("Attach a photo taken at the gate.");
        assertThat(tickets.create(worker, attendanceError(shift, "gate.jpg")).getShift().getId()).isEqualTo(shift);
    }

    @Test
    void msg42_anAttendanceErrorAfterFortyEightHoursIsRefused() {
        Long shift = jdbc.queryForObject("""
                INSERT INTO shift (user_id, zone_id, start_at, end_at, created_by)
                VALUES (?, ?, now() - interval '54 hours', now() - interval '49 hours', ?) RETURNING id""", Long.class, worker, zone, admin);

        assertThatThrownBy(() -> tickets.create(worker, attendanceError(shift, "gate.jpg")))
                .isInstanceOf(BusinessRuleException.class).hasMessage("The period for this request has ended.");
    }

    /**
     * SRS 3.2.22: approving an attendance error opens the Attendance Form; saving it resolves the ticket.
     * SRS 1.2.9 asks no HSE Officer: the Admin decides from the photo and the gate log, so the ticket has no Ask box.
     */
    @Test
    void br66_approvingAnAttendanceErrorGoesThroughTheAttendanceForm() throws Exception {
        Long shift = pastShift(worker, 1);
        Long ticket = tickets.create(worker, attendanceError(shift, "gate.jpg")).getId();

        mvc.perform(get("/tickets/" + ticket).with(as(admin)))
                .andExpect(content().string(not(containsString("/tickets/" + ticket + "/ask"))));
        mvc.perform(post("/tickets/" + ticket + "/decide").param("outcome", "APPROVED").param("note", NOTE).with(as(admin)).with(csrf()))
                .andExpect(redirectedUrl("/attendance/new?ticket=" + ticket));
        mvc.perform(get("/attendance/new").param("ticket", ticket.toString()).with(as(admin)))
                .andExpect(content().string(containsString("This change answers ticket #" + ticket)));

        mvc.perform(post("/attendance").param("workerId", worker.toString())
                        .param("checkInAt", local(shift, "start_at")).param("checkOutAt", local(shift, "end_at"))
                        .param("note", "Gate camera missed the check-in").param("ticketId", ticket.toString())
                        .with(as(admin)).with(csrf()))
                .andExpect(redirectedUrl("/tickets/" + ticket));

        assertThat(textColumn("SELECT status || '/' || outcome FROM ticket WHERE id = ?", ticket)).isEqualTo("RESOLVED/APPROVED");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM check_in WHERE user_id = ? AND method = 'MANUAL'", Integer.class, worker)).isEqualTo(1);
    }

    /** SRS 1.2.9: the Admin rejects an attendance error without any HSE facts. */
    @Test
    void anAttendanceErrorCanBeRejectedWithoutHseFacts() throws Exception {
        Long shift = pastShift(worker, 1);
        Long ticket = tickets.create(worker, attendanceError(shift, "gate.jpg")).getId();

        mvc.perform(post("/tickets/" + ticket + "/decide").param("outcome", "REJECTED").param("note", NOTE).with(as(admin)).with(csrf()))
                .andExpect(redirectedUrl("/tickets/" + ticket));

        assertThat(textColumn("SELECT status || '/' || outcome FROM ticket WHERE id = ?", ticket)).isEqualTo("RESOLVED/REJECTED");
        assertThat(textColumn("SELECT coalesce(hse_facts, '-') FROM ticket WHERE id = ?", ticket)).isEqualTo("-");
    }

    /**
     * MSG32: when the worker already has a visit at that time (the gate saw them come in but got the way out
     * wrong), approving opens the Correct form for that visit instead of adding a second, overlapping one.
     */
    @Test
    void approvingAnAttendanceErrorCorrectsTheVisitTheWorkerAlreadyHas() throws Exception {
        Long shift = pastShift(worker, 1);
        Long visit = visit(worker, shift, false);
        jdbc.update("UPDATE check_in SET check_out_at = check_in_at + interval '1 hour' WHERE id = ?", visit);
        Long ticket = tickets.create(worker, new NewTicket(category("Attendance error"), "Wrong check-out",
                "The gate recorded me leaving too early", "gate.jpg", shift, null, Direction.OUT,
                time(shift, "end_at"), null, null, null)).getId();

        mvc.perform(post("/tickets/" + ticket + "/decide").param("outcome", "APPROVED").param("note", NOTE).with(as(admin)).with(csrf()))
                .andExpect(redirectedUrl("/attendance/" + visit + "/edit?ticket=" + ticket));
        mvc.perform(get("/attendance/" + visit + "/edit").param("ticket", ticket.toString()).with(as(admin)))
                .andExpect(content().string(containsString("This change answers ticket #" + ticket)))
                .andExpect(content().string(containsString(local(shift, "end_at"))));

        Long version = jdbc.queryForObject("SELECT version FROM check_in WHERE id = ?", Long.class, visit);
        mvc.perform(post("/attendance/" + visit).param("checkInAt", local(shift, "start_at")).param("checkOutAt", local(shift, "end_at"))
                        .param("note", "Attendance error ticket #" + ticket).param("version", version.toString())
                        .param("ticketId", ticket.toString()).with(as(admin)).with(csrf()))
                .andExpect(redirectedUrl("/tickets/" + ticket));

        assertThat(textColumn("SELECT status || '/' || outcome FROM ticket WHERE id = ?", ticket)).isEqualTo("RESOLVED/APPROVED");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM check_in WHERE user_id = ?", Integer.class, worker))
                .as("corrected, not a second visit").isEqualTo(1);
        // The form sends minutes; the shift end, made from now(), has seconds.
        assertThat(jdbc.queryForObject("""
                SELECT date_trunc('minute', check_out_at) = (SELECT date_trunc('minute', end_at) FROM shift WHERE id = ?)
                FROM check_in WHERE id = ?""", Boolean.class, shift, visit)).isTrue();
    }

    // --- missing check-out (BR-67) -------------------------------------------------------------

    @Test
    void br67_onlyAnIncompleteVisitCanBeExplained() {
        Long shift = pastShift(worker, 1);
        Long complete = visit(worker, shift, false);

        assertThatThrownBy(() -> tickets.create(worker, explanation(complete)))
                .isInstanceOf(BusinessRuleException.class).hasMessage("Only a visit with incomplete attendance can be explained");
    }

    /** BR-36: a rejected explanation keeps the flag; the visit can't be explained a second time. */
    @Test
    void br36_aRejectedExplanationCannotBeSentAgain() {
        Long shift = pastShift(worker, 1);
        Long visit = visit(worker, shift, true);
        Long first = tickets.create(worker, explanation(visit)).getId();
        tickets.decide(admin, first, TicketOutcome.REJECTED, NOTE);

        assertThatThrownBy(() -> tickets.create(worker, explanation(visit)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("This missing check-out was already explained and rejected; the shift counts half");
    }

    @Test
    void br67_anApprovedExplanationSetsTheCheckOutToTheShiftEndAndClearsTheFlag() {
        Long shift = pastShift(worker, 1);
        Long visit = visit(worker, shift, true);
        Long ticket = tickets.create(worker, explanation(visit)).getId();

        tickets.decide(admin, ticket, TicketOutcome.APPROVED, NOTE);
        flush();

        assertThat(jdbc.queryForObject("""
                SELECT c.check_out_at = s.end_at AND NOT c.incomplete AND NOT c.auto_closed
                FROM check_in c JOIN shift s ON s.id = c.shift_id WHERE c.id = ?""", Boolean.class, visit)).isTrue();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM check_in_correction WHERE check_in_id = ? AND ticket_id = ?",
                Integer.class, visit, ticket)).as("the history names the ticket").isEqualTo(1);
    }

    @Test
    void msg42_anExplanationAfterThreeWorkingDaysIsRefused() {
        Long shift = pastShift(worker, 1);
        Long visit = visit(worker, shift, true);
        jdbc.update("UPDATE check_in SET incomplete_at = now() - interval '8 days' WHERE id = ?", visit);

        assertThatThrownBy(() -> tickets.create(worker, explanation(visit)))
                .isInstanceOf(BusinessRuleException.class).hasMessage("The period for this request has ended.");
    }

    // --- day off (BR-68) and leave early (BR-77) ------------------------------------------------

    @Test
    void msg43_aDayOffNeedsTheFirstDayNotAfterTheLastAndAtMost31Days() {
        LocalDate tomorrow = siteCalendar.today().plusDays(1);

        assertThatThrownBy(() -> tickets.create(worker, dayOff(tomorrow.plusDays(2), tomorrow)))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("can't be before the first");
        assertThatThrownBy(() -> tickets.create(worker, dayOff(tomorrow, null)))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("first and the last day off");
        assertThatThrownBy(() -> tickets.create(worker, dayOff(tomorrow, tomorrow.plusDays(31))))
                .isInstanceOf(BusinessRuleException.class).hasMessage("A day off request covers at most 31 days.");
        assertThat(tickets.create(worker, dayOff(tomorrow, tomorrow.plusDays(30))).getShift())
                .as("a day off has no shift").isNull();
    }

    @Test
    void msg44_aDayOffCanNotStartOnADayThatIsOver() {
        LocalDate yesterday = siteCalendar.today().minusDays(1);

        assertThatThrownBy(() -> tickets.create(worker, dayOff(yesterday, yesterday.plusDays(2))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("A day off request must be sent before the shift of the first day ends.");
    }

    @Test
    void msg44_aDayOffFromTodayIsRefusedOnceTodaysShiftHasEnded() {
        LocalDate today = siteCalendar.today();
        Long shift = jdbc.queryForObject("""
                INSERT INTO shift (user_id, zone_id, start_at, end_at, created_by)
                VALUES (?, ?, ?, ?, ?) RETURNING id""", Long.class, worker, zone,
                siteCalendar.startOfDay(today), siteCalendar.startOfDay(today).plusHours(1), admin);
        org.junit.jupiter.api.Assumptions.assumeTrue(time(shift, "end_at").isBefore(OffsetDateTime.now()));

        assertThatThrownBy(() -> tickets.create(worker, dayOff(today, today)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("A day off request must be sent before the shift of the first day ends.");
    }

    @Test
    void msg45_twoLiveDayOffRequestsCanNotShareADay() {
        LocalDate tomorrow = siteCalendar.today().plusDays(1);
        tickets.create(worker, dayOff(tomorrow, tomorrow.plusDays(2)));

        assertThatThrownBy(() -> tickets.create(worker, dayOff(tomorrow.plusDays(2), tomorrow.plusDays(4))))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("You already have an open request for this.");
        assertThat(tickets.create(worker, dayOff(tomorrow.plusDays(3), tomorrow.plusDays(4))).getId()).isNotNull();
        assertThat(tickets.create(rightPerson, dayOff(tomorrow, tomorrow)).getId()).as("another person").isNotNull();
    }

    /** BR-68: one approved day off covers every regular shift on those days; they are time off, not Absent. */
    @Test
    void br68_anApprovedDayOffCoversEveryShiftOnThoseDays() {
        LocalDate today = siteCalendar.today();
        Long ticket = tickets.create(worker, dayOff(today.plusDays(1), today.plusDays(2))).getId();
        tickets.decide(admin, ticket, TicketOutcome.APPROVED, NOTE);
        // The days then go by: move the request onto three days ago and two days ago
        jdbc.update("UPDATE ticket SET day_from = ?, day_to = ? WHERE id = ?", today.minusDays(3), today.minusDays(2), ticket);
        Long first = shiftOn(worker, today.minusDays(3));
        Long second = shiftOn(worker, today.minusDays(2));
        Long after = shiftOn(worker, today.minusDays(1));

        List<AttendanceCalculator.Row> rows = calculator.rows(List.of(worker),
                siteCalendar.startOfDay(today.minusDays(4)), siteCalendar.startOfDay(today));

        assertThat(rows).hasSize(3);
        for (AttendanceCalculator.Row row : rows) {
            ShiftAttendance.Result result = row.result();
            if (result.shift().id() == after) {
                assertThat(result.flags()).contains(ShiftAttendance.Flag.ABSENT).doesNotContain(ShiftAttendance.Flag.PAID_LEAVE);
            } else {
                assertThat(List.of(first, second)).contains(result.shift().id());
                assertThat(result.flags()).contains(ShiftAttendance.Flag.PAID_LEAVE).doesNotContain(ShiftAttendance.Flag.ABSENT);
                assertThat(result.paidLeaveHours()).isEqualByComparingTo("4.00");
            }
        }
    }

    /** BR-77: approved, the time from the real check-out to the shift end is time off, not early leave. */
    @Test
    void br77_anApprovedLeaveEarlyRequestCountsFromTheRealCheckOut() {
        Long shift = currentShift(worker);
        Long ticket = tickets.create(worker, leaveEarly(shift)).getId();
        tickets.decide(admin, ticket, TicketOutcome.APPROVED, NOTE);
        // The shift then ends: worked from the start, left 90 minutes before the end
        jdbc.update("UPDATE shift SET start_at = now() - interval '5 hours', end_at = now() - interval '1 hour' WHERE id = ?", shift);
        jdbc.update("""
                INSERT INTO check_in (user_id, shift_id, check_in_at, check_out_at, method, recorded_by)
                VALUES (?, ?, now() - interval '5 hours', now() - interval '150 minutes', 'MANUAL', ?)""", worker, shift, admin);

        ShiftAttendance.Result result = calculator.rows(List.of(worker), OffsetDateTime.now().minusDays(1), OffsetDateTime.now()).get(0).result();

        assertThat(result.flags()).contains(ShiftAttendance.Flag.PAID_LEAVE).doesNotContain(ShiftAttendance.Flag.EARLY);
        assertThat(result.paidLeaveHours()).isEqualByComparingTo("1.50");
        assertThat(result.paidHours()).isEqualByComparingTo("2.50");
    }

    /** BR-77, BR-32: rejected, leaving before the end is Left early, not approved. */
    @Test
    void br77_aRejectedLeaveEarlyRequestIsEarlyLeave() {
        Long shift = currentShift(worker);
        tickets.decide(admin, tickets.create(worker, leaveEarly(shift)).getId(), TicketOutcome.REJECTED, NOTE);
        jdbc.update("UPDATE shift SET start_at = now() - interval '5 hours', end_at = now() - interval '1 hour' WHERE id = ?", shift);
        jdbc.update("""
                INSERT INTO check_in (user_id, shift_id, check_in_at, check_out_at, method, recorded_by)
                VALUES (?, ?, now() - interval '5 hours', now() - interval '2 hours', 'MANUAL', ?)""", worker, shift, admin);

        ShiftAttendance.Result result = calculator.rows(List.of(worker), OffsetDateTime.now().minusDays(1), OffsetDateTime.now()).get(0).result();

        assertThat(result.flags()).contains(ShiftAttendance.Flag.EARLY).doesNotContain(ShiftAttendance.Flag.PAID_LEAVE);
        assertThat(result.minutesEarly()).isEqualTo(60);
    }

    @Test
    void msg44_leaveEarlyIsForTodaysShiftBeforeItEnds() {
        Long ended = pastShift(worker, 1);
        assertThatThrownBy(() -> tickets.create(worker, leaveEarly(ended)))
                .isInstanceOf(BusinessRuleException.class).hasMessage("A leave early request must be sent before the shift ends.");

        Long later = shiftOn(worker, siteCalendar.today().plusDays(2));
        assertThatThrownBy(() -> tickets.create(worker, leaveEarly(later)))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("send a day off request");
    }

    @Test
    void msg45_leaveEarlyIsRefusedOnADayThatAlreadyHasADayOff() {
        Long shift = currentShift(worker);
        // Starts now, so its day is today also just after midnight; a day off can't start yesterday.
        jdbc.update("UPDATE shift SET start_at = now() WHERE id = ?", shift);
        LocalDate day = siteCalendar.dateOf(time(shift, "start_at"));
        tickets.create(worker, dayOff(day, day));

        assertThatThrownBy(() -> tickets.create(worker, leaveEarly(shift)))
                .isInstanceOf(BusinessRuleException.class).hasMessage("You already have a day off request for this day.");
    }

    /** BR-77: one leave early request per shift, also after a rejection; a cancelled one doesn't count. */
    @Test
    void br77_aShiftHasOnlyOneLeaveEarlyRequest() {
        Long shift = currentShift(worker);
        Long first = tickets.create(worker, leaveEarly(shift)).getId();
        assertThatThrownBy(() -> tickets.create(worker, leaveEarly(shift)))
                .isInstanceOf(BusinessRuleException.class).hasMessage("A shift can have only one leave early request.");

        tickets.decide(admin, first, TicketOutcome.REJECTED, NOTE);
        assertThatThrownBy(() -> tickets.create(worker, leaveEarly(shift)))
                .as("not again after a rejection")
                .isInstanceOf(BusinessRuleException.class).hasMessage("A shift can have only one leave early request.");

        Long other = currentShift(rightPerson);
        tickets.cancel(rightPerson, tickets.create(rightPerson, leaveEarly(other)).getId());
        assertThat(tickets.create(rightPerson, leaveEarly(other)).getId()).as("again after cancelling").isNotNull();
    }

    /**
     * BR-67, BR-77: someone who sent a leave early request and then left without scanning out is not paid to the
     * shift end: the explained check-out is set to when the request was sent.
     */
    @Test
    void br67_anExplainedCheckOutAfterALeaveEarlyRequestIsWhenTheRequestWasSent() {
        Long shift = currentShift(worker);
        Long visit = visit(worker, shift, true);
        Long leave = tickets.create(worker, leaveEarly(shift)).getId();
        flush();
        Long ticket = tickets.create(worker, explanation(visit)).getId();

        tickets.decide(admin, ticket, TicketOutcome.APPROVED, NOTE);
        flush();

        assertThat(jdbc.queryForObject("""
                SELECT c.check_out_at = t.created_at AND NOT c.incomplete
                FROM check_in c, ticket t WHERE c.id = ? AND t.id = ?""", Boolean.class, visit, leave)).isTrue();
    }


    /**
     * BR-77: the face scanner checks a person out early only on a shift with a live leave early request
     * or a live day off covering its day; never through a rejected request or for an overtime shift.
     */
    @Test
    void theDetectionRoleSeesWhichShiftsHaveTimeOff() {
        Long leaving = currentShift(worker);
        tickets.create(worker, leaveEarly(leaving));
        Long dayOffShift = jdbc.queryForObject("""
                INSERT INTO shift (user_id, zone_id, start_at, end_at, created_by)
                VALUES (?, ?, now() + interval '20 hours', now() + interval '22 hours', ?) RETURNING id""", Long.class, worker, zone, admin);
        LocalDate day = siteCalendar.dateOf(time(dayOffShift, "start_at"));
        tickets.decide(admin, tickets.create(worker, dayOff(day, day)).getId(), TicketOutcome.APPROVED, NOTE);
        Long overtime = jdbc.queryForObject("""
                INSERT INTO shift (user_id, zone_id, start_at, end_at, created_by, kind, reason)
                VALUES (?, ?, now() + interval '22 hours 30 minutes', now() + interval '23 hours 50 minutes', ?, 'OVERTIME',
                        'Finishing the concrete pour') RETURNING id""", Long.class, worker, zone, admin);
        Long rejected = currentShift(rightPerson);
        tickets.decide(admin, tickets.create(rightPerson, leaveEarly(rejected)).getId(), TicketOutcome.REJECTED, NOTE);
        Long none = jdbc.queryForObject("""
                INSERT INTO shift (user_id, zone_id, start_at, end_at, created_by)
                VALUES (?, ?, now() + interval '20 hours', now() + interval '22 hours', ?) RETURNING id""", Long.class, rightPerson, zone, admin);

        jdbc.execute("SET LOCAL ROLE steelsight_detection");
        try {
            assertThat(jdbc.queryForList("SELECT time_off_shift_ids(?)", Long.class, worker))
                    .containsExactlyInAnyOrder(leaving, dayOffShift).doesNotContain(overtime);
            assertThat(jdbc.queryForList("SELECT time_off_shift_ids()", Long.class))
                    .contains(leaving, dayOffShift).doesNotContain(overtime, rejected, none);
            assertThat(jdbc.queryForObject("SELECT has_table_privilege('ticket', 'SELECT')", Boolean.class))
                    .as("the scanner still reads no ticket").isFalse();
        } finally {
            jdbc.execute("RESET ROLE");
        }
    }

    // --- handling (BR-61, BR-62, BR-69) --------------------------------------------------------

    /** BR-62: only the creator cancels, and only while OPEN. */
    @Test
    void br62_theCreatorCancelsAnOpenTicketOnly() {
        Long first = tickets.create(worker, NewTicket.other(category("Other"), "New gloves", "My gloves are torn")).getId();
        Long second = tickets.create(worker, NewTicket.other(category("Other"), "New boots", "My boots are torn")).getId();

        assertThatThrownBy(() -> tickets.cancel(rightPerson, first)).isInstanceOf(AccessDeniedException.class);
        assertThat(tickets.cancel(worker, first).getStatus().name()).isEqualTo("CANCELLED");

        // The Admin has started on it (an attendance error being corrected, or a PPE appeal with the HSE Officer asked)
        jdbc.update("UPDATE ticket SET status = 'IN_PROGRESS' WHERE id = ?", second);
        em.clear();
        assertThatThrownBy(() -> tickets.cancel(worker, second))
                .isInstanceOf(BusinessRuleException.class).hasMessage("Only an open ticket can be cancelled");
    }

    /** BR-61: every active Admin is told of a new ticket, never the creator. */
    @Test
    void br61_everyAdminIsToldOfANewTicket() {
        tickets.create(worker, NewTicket.other(category("Other"), "New gloves", "My gloves are torn"));

        assertThat(jdbc.queryForObject("SELECT count(*) FROM notification WHERE kind = 'TICKET_CREATED' AND user_id IN (?, ?)",
                Integer.class, admin, otherAdmin)).isEqualTo(2);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM notification WHERE kind = 'TICKET_CREATED' AND user_id = ?",
                Integer.class, hse)).isZero();
    }

    /** SRS 3.2.22 #4: an HSE Officer the Admin asks about a PPE appeal reads it and writes the facts; another may not. */
    @Test
    void anAskedHseOfficerReadsTheAppealAndWritesTheFacts() throws Exception {
        Long ticket = tickets.openDispute(worker, violation(worker, camera, "NO_VEST"), null, "I wore my vest the whole time").getId();

        mvc.perform(get("/tickets/" + ticket).with(as(hse))).andExpect(status().isForbidden());
        mvc.perform(post("/tickets/" + ticket + "/ask").param("officerId", hse.toString()).with(as(admin)).with(csrf()))
                .andExpect(flash().attribute("success", "The HSE Officer was asked for the facts."));

        mvc.perform(get("/tickets/" + ticket).with(as(hse))).andExpect(status().isOk());
        assertThat(textColumn("SELECT status FROM ticket WHERE id = ?", ticket)).isEqualTo("IN_PROGRESS");
        mvc.perform(get("/tickets/" + ticket).with(as(hse)))
                .andExpect(content().string(containsString("What did you see?")))
                .andExpect(content().string(not(containsString("Ask an HSE Officer"))));
        mvc.perform(post("/tickets/" + ticket + "/facts").param("hseFacts", "Too short").with(as(hse)).with(csrf()))
                .andExpect(flash().attributeExists("error"));
        mvc.perform(post("/tickets/" + ticket + "/facts").param("hseFacts", FACTS).with(as(hse)).with(csrf()))
                .andExpect(flash().attributeExists("success"));
        assertThat(textColumn("SELECT hse_facts FROM ticket WHERE id = ?", ticket)).isEqualTo(FACTS);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM notification WHERE user_id = ? AND kind = 'HSE_FACTS_GIVEN'", Integer.class, admin))
                .isEqualTo(1);
        mvc.perform(post("/tickets/" + ticket + "/facts").param("hseFacts", FACTS).with(as(otherHse)).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/tickets/" + ticket + "/facts").param("hseFacts", FACTS).with(as(worker)).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/tickets/" + ticket).with(as(otherHse))).andExpect(status().isForbidden());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM notification WHERE user_id = ? AND kind = 'ASKED_FOR_FACTS'", Integer.class, hse))
                .isEqualTo(1);
    }

    /** SRS 1.2.8: only a PPE appeal asks an HSE Officer; a missing check-out doesn't. */
    @Test
    void aMissingCheckOutTicketHasNoAskHseAndNoHseFacts() throws Exception {
        Long shift = pastShift(worker, 1);
        Long ticket = tickets.create(worker, explanation(visit(worker, shift, true))).getId();

        mvc.perform(get("/tickets/" + ticket).with(as(admin)))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Ask an HSE Officer"))))
                .andExpect(content().string(not(containsString("name=\"hseFacts\""))));
        mvc.perform(post("/tickets/" + ticket + "/ask").param("officerId", hse.toString()).with(as(admin)).with(csrf()))
                .andExpect(flash().attribute("error", "Only a PPE appeal asks an HSE Officer for the facts"));
        mvc.perform(post("/tickets/" + ticket + "/facts").param("hseFacts", FACTS).with(as(admin)).with(csrf()))
                .andExpect(flash().attribute("error", "Only a PPE appeal asks an HSE Officer for the facts"));
        assertThat(jdbc.queryForObject("SELECT count(*) FROM ticket_participant WHERE ticket_id = ?", Integer.class, ticket)).isZero();
    }

    /** SRS 3.2.22 #4: the HSE Officer on duty when the violation was detected comes first and is chosen already. */
    @Test
    void theHseOfficerOnDutyAtTheViolationIsSuggestedFirst() throws Exception {
        jdbc.update("""
                INSERT INTO shift (user_id, zone_id, start_at, end_at, created_by)
                VALUES (?, ?, now() - interval '1 hour', now() + interval '1 hour', ?)""", otherHse, zone, admin);
        Long ticket = tickets.openDispute(worker, violation(worker, camera, "NO_VEST"), null, "I wore my vest the whole time").getId();
        String onDuty = textColumn("SELECT full_name FROM app_user WHERE id = ?", otherHse);

        assertThat(tickets.listHseToAsk(admin, ticket).get(0).officer().getId()).isEqualTo(otherHse);
        mvc.perform(get("/tickets/" + ticket).with(as(admin)))
                .andExpect(content().string(containsString("selected=\"selected\">" + onDuty + " (on duty at that time)")));
    }

    /** SRS 1.2.9: an attendance error is settled by the Admin alone; no HSE Officer is asked or listed. */
    @Test
    void anAttendanceErrorAsksNoHseOfficer() throws Exception {
        Long shift = pastShift(worker, 1);
        Long ticket = tickets.create(worker, attendanceError(shift, "gate.jpg")).getId();

        assertThat(tickets.listHseToAsk(admin, ticket)).isEmpty();
        mvc.perform(get("/tickets/" + ticket).with(as(admin)))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Ask an HSE Officer"))))
                .andExpect(content().string(not(containsString("name=\"hseFacts\""))));
        mvc.perform(post("/tickets/" + ticket + "/ask").param("officerId", hse.toString()).with(as(admin)).with(csrf()))
                .andExpect(flash().attribute("error", "Only a PPE appeal asks an HSE Officer for the facts"));
    }

    /** BR-62: the creator is told of the decision with the note. */
    @Test
    void br62_theCreatorIsToldTheDecision() {
        Long ticket = tickets.create(worker, NewTicket.other(category("Other"), "New gloves", "My gloves are torn")).getId();

        tickets.decide(admin, ticket, TicketOutcome.REJECTED, NOTE);

        assertThat(jdbc.queryForObject("SELECT params->>'outcome' FROM notification WHERE user_id = ? AND kind = 'TICKET_DECIDED'",
                String.class, worker)).isEqualTo("REJECTED");
    }

    /** BR-69: the queue shows the age in working days; Sunday doesn't count. */
    @Test
    void br69_theAgeCountsWorkingDaysOnly() {
        Long ticket = tickets.create(worker, NewTicket.other(category("Other"), "New gloves", "My gloves are torn")).getId();
        jdbc.update("UPDATE ticket SET created_at = now() - interval '7 days' WHERE id = ?", ticket);
        flush();
        em.clear();

        assertThat(tickets.ageInWorkingDays(tickets.get(admin, ticket))).isEqualTo(6);
    }

    // --- helpers -------------------------------------------------------------------------------

    private Long monthEndViolation(String confirmedAt) {
        Long id = jdbc.queryForObject("""
                INSERT INTO violation (camera_id, violation_type, detected_at, snapshot_path)
                VALUES (?, 'NO_VEST', ?::timestamptz - interval '1 hour', 'e.jpg') RETURNING id""", Long.class, camera, confirmedAt);
        confirmFor(id, worker);
        jdbc.update("UPDATE violation SET reviewed_at = ?::timestamptz WHERE id = ?", confirmedAt, id);
        return id;
    }

    private NewTicket attendanceError(Long shift, String photo) {
        return new NewTicket(category("Attendance error"), "Missing check-in", "The gate did not record my check-in",
                photo, shift, null, Direction.IN, time(shift, "start_at"), null, null, null);
    }

    private NewTicket explanation(Long visit) {
        return new NewTicket(category("Missing check-out"), "Forgot to check out", "I left by the side gate at the shift end",
                null, null, visit, null, null, null, null, null);
    }

    private NewTicket dayOff(LocalDate from, LocalDate to) {
        return new NewTicket(category("Day off request"), "Days off", "Family wedding in my home town",
                null, null, null, null, null, LeaveType.PAID, from, to);
    }

    private NewTicket leaveEarly(Long shift) {
        return new NewTicket(category("Leave early request"), "Leave early", "My child is sick, I have to go home",
                null, shift, null, null, null, LeaveType.PAID, null, null);
    }

    /** A 4-hour shift from 07:30 site time on that day. */
    private Long shiftOn(Long user, LocalDate day) {
        OffsetDateTime start = siteCalendar.startOfDay(day).plusHours(7).plusMinutes(30);
        return jdbc.queryForObject("""
                INSERT INTO shift (user_id, zone_id, start_at, end_at, created_by)
                VALUES (?, ?, ?, ?, ?) RETURNING id""", Long.class, user, zone, start, start.plusHours(4), admin);
    }

    /** A shift that started an hour ago and ends in 3 hours. */
    private Long currentShift(Long user) {
        return jdbc.queryForObject("""
                INSERT INTO shift (user_id, zone_id, start_at, end_at, created_by)
                VALUES (?, ?, now() - interval '1 hour', now() + interval '3 hours', ?) RETURNING id""", Long.class, user, zone, admin);
    }

    /** A 4-hour shift that ended this many hours ago. */
    private Long pastShift(Long user, int endedHoursAgo) {
        return jdbc.queryForObject("""
                INSERT INTO shift (user_id, zone_id, start_at, end_at, created_by)
                VALUES (?, ?, now() - make_interval(hours => ?), now() - make_interval(hours => ?), ?) RETURNING id""",
                Long.class, user, zone, endedHoursAgo + 4, endedHoursAgo, admin);
    }

    private Long futureShift(Long user) {
        return jdbc.queryForObject("""
                INSERT INTO shift (user_id, zone_id, start_at, end_at, created_by)
                VALUES (?, ?, now() + interval '1 hour', now() + interval '5 hours', ?) RETURNING id""", Long.class, user, zone, admin);
    }

    private Long visit(Long user, Long shift, boolean incomplete) {
        return jdbc.queryForObject("""
                INSERT INTO check_in (user_id, shift_id, check_in_at, check_out_at, method, recorded_by, incomplete, incomplete_at)
                SELECT ?, s.id, s.start_at, CASE WHEN ? THEN NULL ELSE s.end_at END, 'MANUAL', ?, ?, CASE WHEN ? THEN now() END
                FROM shift s WHERE s.id = ? RETURNING id""", Long.class, user, incomplete, admin, incomplete, incomplete, shift);
    }

    private OffsetDateTime time(Long shift, String column) {
        return jdbc.queryForObject("SELECT " + column + " FROM shift WHERE id = ?", OffsetDateTime.class, shift);
    }

    private String local(Long shift, String column) {
        return textColumn("SELECT to_char(" + column + " AT TIME ZONE 'Asia/Ho_Chi_Minh', 'YYYY-MM-DD\"T\"HH24:MI') FROM shift WHERE id = ?", shift);
    }

    private Integer score(Long user) {
        return jdbc.queryForObject("SELECT score FROM safety_scores(now()) WHERE user_id = ?", Integer.class, user);
    }
}
