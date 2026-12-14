package pr13;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Бронирование переговорных комнат.
 * Автор: Бараев Роман Олегович, группа ЭФБО-04-25.
 * Вариант 7: максимальная длительность 40 минут; соприкасающиеся интервалы разрешены.
 */
public class BookingService {
    static final Duration MIN_DURATION = Duration.ofMinutes(15);
    /** Вариант 7: максимальная длительность 40 минут (базовое правило — 8 ч). */
    static final Duration MAX_DURATION = Duration.ofMinutes(40);
    /** В варианте 7 буфер не задан: сохраняется базовое правило соприкосновения. */
    static final Duration BUFFER = Duration.ZERO;

    private final BookingRepository repository;
    private final Clock clock;
    private int sequence;

    public BookingService(BookingRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /** Создать бронирование или выбросить исключение с причиной отказа. */
    public Booking book(String roomId, LocalDateTime start, LocalDateTime end) {
        validateInterval(roomId, start, end);
        Optional<Booking> conflict = findConflict(roomId, start, end);
        if (conflict.isPresent()) {
            Booking c = conflict.get();
            throw new BookingConflictException(c.id(), "интервал пересекается с бронированием " + c.id()
                    + " [" + c.start() + " – " + c.end() + "] с учётом буфера " + BUFFER.toMinutes() + " мин");
        }
        Booking booking = new Booking("B-" + (++sequence), roomId, start, end);
        repository.save(booking);
        return booking;
    }

    /** Проверка доступности без изменения репозитория. */
    public boolean isAvailable(String roomId, LocalDateTime start, LocalDateTime end) {
        validateInterval(roomId, start, end);
        return findConflict(roomId, start, end).isEmpty();
    }

    void validateInterval(String roomId, LocalDateTime start, LocalDateTime end) {
        if (roomId == null || roomId.isBlank()) throw new IllegalArgumentException("комната не указана");
        if (start == null || end == null) throw new IllegalArgumentException("начало и окончание обязательны");
        if (!end.isAfter(start)) throw new IllegalArgumentException("окончание " + end + " должно быть строго позже начала " + start);
        Duration d = Duration.between(start, end);
        if (d.compareTo(MIN_DURATION) < 0 || d.compareTo(MAX_DURATION) > 0) {
            throw new IllegalArgumentException("длительность " + d.toMinutes() + " мин вне диапазона "
                    + MIN_DURATION.toMinutes() + "–" + MAX_DURATION.toMinutes() + " мин");
        }
        if (start.isBefore(LocalDateTime.now(clock))) {
            throw new IllegalArgumentException("нельзя бронировать время в прошлом: " + start);
        }
    }

    private Optional<Booking> findConflict(String roomId, LocalDateTime start, LocalDateTime end) {
        for (Booking b : repository.findByRoom(roomId)) {
            if (overlaps(b, start, end)) return Optional.of(b);
        }
        return Optional.empty();
    }

    /**
     * Интервалы [aStart, aEnd) и [bStart, bEnd) конфликтуют, если aStart < bEnd и bStart < aEnd.
     * Буфер расширяет оба интервала: окончание существующего и нового сдвигается на BUFFER.
     */
    static boolean overlaps(Booking existing, LocalDateTime start, LocalDateTime end) {
        return start.isBefore(existing.end().plus(BUFFER)) && existing.start().isBefore(end.plus(BUFFER));
    }
}
