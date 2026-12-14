package pr16;

/** Результат обработки одного документа. */
public record ProcessingResult(String documentId, int words) { }
