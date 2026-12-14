package pr11;

/** Сырые поля строки до валидации. */
public record ClientDraft(int lineNumber, String inn, String name, String email) { }
