package pr11;

/** Импорт невозможен целиком (например, файл не открывается). */
public class ImportFailedException extends Exception {
    public ImportFailedException(String message, Throwable cause) { super(message, cause); }
}
