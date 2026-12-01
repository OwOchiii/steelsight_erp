package orochi.steelsight.web;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/**
 * The times a leave request starts with (WF 1.2.12 step 1), so the usual cases need no typing:
 * a future shift is taken off whole, and today's shift is left from now until its end.
 * The worker can still change both; BR-68 checks them when the form is sent.
 */
public record LeaveTimes(LocalTime from, LocalTime to) {

    public static LeaveTimes suggest(LocalDateTime shiftStart, LocalDateTime shiftEnd, LocalDateTime now) {
        LocalDateTime from = now.isBefore(shiftStart) ? shiftStart : now.truncatedTo(ChronoUnit.MINUTES);
        return new LeaveTimes(from.toLocalTime(), shiftEnd.toLocalTime());
    }
}
