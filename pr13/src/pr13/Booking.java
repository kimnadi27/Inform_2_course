package pr13;

import java.time.Duration;
import java.time.LocalDateTime;

/** Бронирование переговорной: полуоткрытый интервал [start, end). */
public record Booking(String id, String roomId, LocalDateTime start, LocalDateTime end) {
    public Duration duration() { return Duration.between(start, end); }
}
