package task.common;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

public final class BusinessDates {
    private static final ZoneId TOKYO = ZoneId.of("Asia/Tokyo");

    private BusinessDates() {}

    public static LocalDate today(Clock clock) {
        return LocalDate.now(clock.withZone(TOKYO));
    }
}
