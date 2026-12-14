package pr11;

/** Строка не может быть разобрана на поля. */
public class LineFormatException extends Exception {
    public LineFormatException(String message) { super(message); }
}
