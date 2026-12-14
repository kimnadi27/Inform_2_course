package pr13;

/** Запрошенный интервал пересекается с существующим бронированием. */
public class BookingConflictException extends RuntimeException {
    private final String conflictingId;

    public BookingConflictException(String conflictingId, String message) {
        super(message);
        this.conflictingId = conflictingId;
    }

    public String getConflictingId() { return conflictingId; }
}
