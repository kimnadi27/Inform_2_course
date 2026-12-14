package pr11;

import java.util.ArrayList;
import java.util.List;

/** Проверка бизнес-правил полей клиента. */
public class ClientValidator {
    /**
     * Вариант 7: обязательное поле — наименование клиента; оно не может быть пустым
     * и должно содержать не более 40 символов. Единственное место параметра.
     */
    static final int NAME_MAX_LENGTH = 40;

    public ValidationResult validate(ClientDraft d) {
        List<String> errors = new ArrayList<>();
        if (!d.inn().matches("\\d{10}|\\d{12}")) {
            errors.add("ИНН должен содержать 10 или 12 цифр, получено «" + d.inn() + "»");
        }
        if (d.name().isEmpty()) {
            errors.add("наименование клиента обязательно (вариант 7)");
        } else if (d.name().length() > NAME_MAX_LENGTH) {
            errors.add("наименование длиннее " + NAME_MAX_LENGTH + " символов: " + d.name().length());
        }
        if (!isValidEmail(d.email())) {
            errors.add("email должен содержать один символ @ и непустые части, получено «" + d.email() + "»");
        }
        return new ValidationResult(errors);
    }

    static boolean isValidEmail(String email) {
        int at = email.indexOf('@');
        return at > 0 && at == email.lastIndexOf('@') && at < email.length() - 1;
    }
}
