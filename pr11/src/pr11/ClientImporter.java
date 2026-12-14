package pr11;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Импорт клиентов: ошибка открытия файла прерывает операцию целиком,
 * ошибка отдельной строки фиксируется в ImportResult, и импорт продолжается.
 * Автор: Бараев Роман Олегович, группа ЭФБО-04-25.
 */
public class ClientImporter {
    private final ClientCsvParser parser;
    private final ClientValidator validator;
    private final ClientRepository repository;

    public ClientImporter(ClientCsvParser parser, ClientValidator validator, ClientRepository repository) {
        this.parser = parser;
        this.validator = validator;
        this.repository = repository;
    }

    public ImportResult importFile(Path path) throws ImportFailedException {
        ImportResult result = new ImportResult();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                throw new ImportFailedException("файл " + path + " пуст: нет строки заголовка", null);
            }
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                importLine(line, lineNumber, result);
            }
        } catch (IOException e) {
            throw new ImportFailedException("не удалось прочитать файл " + path + ": " + e.getClass().getSimpleName() + " " + e.getMessage(), e);
        }
        return result;
    }

    /** Обработка одной строки; исключения строки локализуются здесь и не прерывают цикл. */
    private void importLine(String line, int lineNumber, ImportResult result) {
        try {
            ClientDraft draft = parser.parse(line, lineNumber);
            ValidationResult validation = validator.validate(draft);
            if (!validation.isValid()) {
                result.addError(lineNumber, validation.message());
                return;
            }
            if (repository.findByInn(draft.inn()).isPresent()) {
                result.addError(lineNumber, "дубликат ИНН " + draft.inn() + ": запись отклонена, первая принятая запись сохраняется");
                return;
            }
            repository.save(new Client(draft.inn(), draft.name(), draft.email()));
            result.addAccepted();
        } catch (LineFormatException e) {
            result.addError(lineNumber, e.getMessage());
        }
    }
}
