package pr11;

/** Ошибка конкретной строки: номер строки файла и причина. */
public record ImportError(int lineNumber, String reason) {
    @Override public String toString() { return "строка " + lineNumber + ": " + reason; }
}
