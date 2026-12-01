package orochi.steelsight.attendance.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import orochi.steelsight.identity.service.AccessPolicy;
import orochi.steelsight.identity.service.Permissions;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * SRS 1.2.10: visits still open more than 20 minutes after their shift end, and less than 4 hours after
 * it, when the system closes them. The Admin's home page shows them and refreshes the list by itself.
 */
@Service
@RequiredArgsConstructor
public class OpenVisits {

    private final AccessPolicy access;
    private final JdbcTemplate jdbc;

    public record Row(long checkInId, String name, String code, OffsetDateTime shiftStart, OffsetDateTime shiftEnd) {

        public long minutesPastEnd() {
            return Math.max(0, Duration.between(shiftEnd, OffsetDateTime.now()).toMinutes());
        }
    }

    @Transactional(readOnly = true)
    public List<Row> afterShift(Long actorId) {
        access.require(actorId, Permissions.SHIFT_UPDATE_ALL);   // the Admin only: HSE handles PPE violations
        return jdbc.query("""
                SELECT c.id, u.full_name, u.employee_code, s.start_at, s.end_at
                FROM check_in c JOIN shift s ON s.id = c.shift_id JOIN app_user u ON u.id = c.user_id
                WHERE c.check_out_at IS NULL AND s.status <> 'CANCELLED'
                  AND s.end_at + interval '20 minutes' <= now() AND s.end_at + interval '4 hours' > now()
                ORDER BY s.end_at, u.full_name""", (row, n) -> new Row(row.getLong(1), row.getString(2), row.getString(3),
                row.getObject(4, OffsetDateTime.class), row.getObject(5, OffsetDateTime.class)));
    }
}
