package pr11;

import java.util.List;

/** Результат валидации: пустой список ошибок означает корректную запись. */
public record ValidationResult(List<String> errors) {
    public boolean isValid() { return errors.isEmpty(); }
    public String message() { return String.join("; ", errors); }
}
