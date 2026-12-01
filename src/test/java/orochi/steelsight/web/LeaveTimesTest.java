package orochi.steelsight.web;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class LeaveTimesTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 12, 2, 7, 30);
    private static final LocalDateTime END = LocalDateTime.of(2026, 12, 2, 17, 30);

    @Test
    void aFutureShiftIsTakenOffWhole() {
        LeaveTimes times = LeaveTimes.suggest(START, END, LocalDateTime.of(2026, 12, 1, 20, 0));

        assertThat(times).isEqualTo(new LeaveTimes(LocalTime.of(7, 30), LocalTime.of(17, 30)));
    }

    @Test
    void duringTheShiftTheLeaveRunsFromNowToTheShiftEnd() {
        LeaveTimes times = LeaveTimes.suggest(START, END, LocalDateTime.of(2026, 12, 2, 14, 2, 41));

        assertThat(times).isEqualTo(new LeaveTimes(LocalTime.of(14, 2), LocalTime.of(17, 30)));
    }
}
