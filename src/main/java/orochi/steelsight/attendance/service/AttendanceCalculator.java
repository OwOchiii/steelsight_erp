package orochi.steelsight.attendance.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import orochi.steelsight.calendar.SiteCalendar;
import orochi.steelsight.ticketing.model.LeaveType;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads shifts, visits, approved leave and pending overtime, and works out each shift with
 * ShiftAttendance (SRS 3.2.39). The one place every page and the monthly report get their numbers.
 * No permission check: callers decide whose attendance a user may see.
 */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AttendanceCalculator {

    private final JdbcTemplate jdbc;
    private final SiteCalendar calendar;

    /** One shift of one person, with its zone and its result. */
    public record Row(Long userId, String zone, String kind, String status, ShiftAttendance.Result result) {
    }

    /** Every shift that starts in [from, to) of these people, not cancelled, in start order. */
    public List<Row> rows(Collection<Long> userIds, OffsetDateTime from, OffsetDateTime to) {
        if (userIds.isEmpty()) {
            return List.of();
        }
        Long[] ids = userIds.toArray(Long[]::new);
        record ShiftLine(long id, long userId, OffsetDateTime start, OffsetDateTime end, String kind, String status, String zone) {
        }
        List<ShiftLine> shifts = jdbc.query("""
                SELECT s.id, s.user_id, s.start_at, s.end_at, s.kind, s.status, z.name
                FROM shift s JOIN zone z ON z.id = s.zone_id
                WHERE s.user_id = ANY (?) AND s.status <> 'CANCELLED' AND s.start_at >= ? AND s.start_at < ?
                ORDER BY s.start_at, s.id""", (row, n) -> new ShiftLine(row.getLong(1), row.getLong(2), time(row.getTimestamp(3)),
                time(row.getTimestamp(4)), row.getString(5), row.getString(6), row.getString(7)), ids, from, to);
        if (shifts.isEmpty()) {
            return List.of();
        }
        Long[] shiftIds = shifts.stream().map(ShiftLine::id).toArray(Long[]::new);

        Map<Long, List<ShiftAttendance.Visit>> visits = new HashMap<>();
        jdbc.query("""
                SELECT s.id AS shift_id, c.id, c.check_in_at, c.check_out_at, c.auto_closed, c.incomplete, c.incomplete_at,
                       (c.method = 'MANUAL' OR EXISTS (SELECT 1 FROM check_in_correction k WHERE k.check_in_id = c.id)) AS edited,
                       EXISTS (SELECT 1 FROM ticket t WHERE t.check_in_id = c.id AND t.status = 'RESOLVED'
                               AND t.outcome = 'REJECTED' AND t.deleted_at IS NULL) AS explanation_rejected
                FROM shift s JOIN check_in c ON c.user_id = s.user_id
                WHERE s.id = ANY (?)
                  AND (c.shift_id = s.id
                       OR ((c.shift_id IS NULL OR s.kind = 'OVERTIME')   -- BR-38: a visit that ran on into the overtime shift
                           AND c.check_in_at < s.end_at AND COALESCE(c.check_out_at, now()) > s.start_at))
                ORDER BY c.check_in_at""", row -> {
            visits.computeIfAbsent(row.getLong(1), k -> new ArrayList<>()).add(new ShiftAttendance.Visit(row.getLong(2),
                    time(row.getTimestamp(3)), time(row.getTimestamp(4)), row.getBoolean(5), row.getBoolean(6),
                    time(row.getTimestamp(7)), row.getBoolean(8), row.getBoolean(9)));
        }, (Object) shiftIds);

        // Approved time off: older leave tickets with clock times and leave early requests by their shift,
        // day off requests by the days they cover (BR-68, BR-77)
        Map<Long, List<ShiftAttendance.Leave>> leaves = new HashMap<>();
        jdbc.query("""
                SELECT t.shift_id, t.leave_type, t.leave_from, t.leave_to, c.code
                FROM ticket t JOIN ticket_category c ON c.id = t.category_id
                WHERE t.shift_id = ANY (?) AND c.code IN ('LEAVE', 'LEAVE_EARLY') AND t.status = 'RESOLVED'
                  AND t.outcome = 'APPROVED' AND t.deleted_at IS NULL AND t.leave_type IS NOT NULL
                  AND (c.code = 'LEAVE_EARLY' OR t.leave_from IS NOT NULL)""", row -> {
            LeaveType type = LeaveType.valueOf(row.getString(2));
            leaves.computeIfAbsent(row.getLong(1), k -> new ArrayList<>()).add("LEAVE_EARLY".equals(row.getString(5))
                    ? ShiftAttendance.Leave.leaveEarly(type)
                    : new ShiftAttendance.Leave(type, time(row.getTimestamp(3)), time(row.getTimestamp(4))));
        }, (Object) shiftIds);
        record DayOff(long userId, LeaveType type, LocalDate from, LocalDate to) {
        }
        List<DayOff> daysOff = jdbc.query("""
                SELECT t.created_by, t.leave_type, t.day_from, t.day_to
                FROM ticket t JOIN ticket_category c ON c.id = t.category_id
                WHERE t.created_by = ANY (?) AND c.code = 'LEAVE' AND t.status = 'RESOLVED' AND t.outcome = 'APPROVED'
                  AND t.deleted_at IS NULL AND t.day_from IS NOT NULL AND t.leave_type IS NOT NULL
                  AND t.day_from <= ? AND t.day_to >= ?""", (row, n) -> new DayOff(row.getLong(1),
                LeaveType.valueOf(row.getString(2)), row.getObject(3, LocalDate.class), row.getObject(4, LocalDate.class)),
                ids, calendar.dateOf(to).plusDays(1), calendar.dateOf(from).minusDays(1));
        for (ShiftLine line : shifts) {
            if ("OVERTIME".equals(line.kind())) {
                continue;
            }
            LocalDate day = calendar.dateOf(line.start());
            for (DayOff off : daysOff) {
                if (off.userId() == line.userId() && !day.isBefore(off.from()) && !day.isAfter(off.to())) {
                    leaves.computeIfAbsent(line.id(), k -> new ArrayList<>()).add(ShiftAttendance.Leave.dayOff(off.type()));
                }
            }
        }

        Map<Long, List<ShiftAttendance.PendingOvertime>> pending = new HashMap<>();
        jdbc.query("""
                SELECT shift_id, status, start_at, end_at, expires_at FROM pending_overtime WHERE shift_id = ANY (?)""", row -> {
            pending.computeIfAbsent(row.getLong(1), k -> new ArrayList<>()).add(new ShiftAttendance.PendingOvertime(
                    row.getString(2), time(row.getTimestamp(3)), time(row.getTimestamp(4)), time(row.getTimestamp(5))));
        }, (Object) shiftIds);

        int explanationDays = jdbc.queryForObject("SELECT explanation_working_days FROM company_setting", Integer.class);
        OffsetDateTime now = OffsetDateTime.now();

        List<Row> rows = new ArrayList<>();
        for (ShiftLine line : shifts) {
            ShiftAttendance.Result result = ShiftAttendance.of(
                    new ShiftAttendance.Shift(line.id(), line.start(), line.end(), "OVERTIME".equals(line.kind())),
                    visits.getOrDefault(line.id(), List.of()), leaves.getOrDefault(line.id(), List.of()),
                    pending.getOrDefault(line.id(), List.of()), now,
                    flagged -> calendar.deadline(flagged, explanationDays));
            rows.add(new Row(line.userId(), line.zone(), line.kind(), line.status(), result));
        }
        rows.sort(Comparator.comparing((Row r) -> r.result().shift().start()));
        return rows;
    }

    /** One shift of this person, worked out like every other page; empty when it's cancelled. */
    public java.util.Optional<Row> row(long userId, long shiftId, OffsetDateTime start) {
        return rows(List.of(userId), start, start.plusSeconds(1)).stream()
                .filter(row -> row.result().shift().id() == shiftId)
                .findFirst();
    }

    public ShiftAttendance.Summary summary(List<Row> rows) {
        return ShiftAttendance.Summary.of(rows.stream().map(Row::result).toList());
    }

    private static OffsetDateTime time(Timestamp value) {
        return value == null ? null : value.toInstant().atOffset(ZoneOffset.UTC);
    }
}
