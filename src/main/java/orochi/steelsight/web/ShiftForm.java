package orochi.steelsight.web;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;
import orochi.steelsight.scheduling.model.ShiftKind;
import orochi.steelsight.scheduling.service.ShiftService;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * The Shift Form (SRS 3.2.10). The Admin picks any start and end (a frame only fills them in); a Manager
 * picks a frame, which sets them.
 */
@Getter
@Setter
public class ShiftForm {
    private Long workerId;
    private Long zoneId;
    private ShiftKind kind = ShiftKind.REGULAR;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate day;
    /** HH:mm, as an input of type time sends and shows it; the locale style (7:00 AM) can't be shown there. */
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime start;
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime end;
    /** A Manager's choice; when set, it decides the start and end. */
    private Frame frame;
    private String reason;
    private Long pendingOvertimeId;
    private long version;

    public enum Frame {
        MORNING(ShiftService.MORNING_START, ShiftService.MORNING_END),
        AFTERNOON(ShiftService.AFTERNOON_START, ShiftService.AFTERNOON_END);

        final LocalTime start;
        final LocalTime end;

        Frame(LocalTime start, LocalTime end) {
            this.start = start;
            this.end = end;
        }

        static Frame of(LocalTime start, LocalTime end) {
            for (Frame frame : values()) {
                if (frame.start.equals(start) && frame.end.equals(end)) {
                    return frame;
                }
            }
            return null;
        }
    }
}
