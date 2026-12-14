package pr11;

/** Разбор одной строки: inn;name;email, разделитель «;». */
public class ClientCsvParser {
    static final int FIELDS = 3;

    public ClientDraft parse(String line, int lineNumber) throws LineFormatException {
        if (line == null || line.isBlank()) {
            throw new LineFormatException("пустая строка");
        }
        String[] p = line.split(";", -1);
        if (p.length != FIELDS) {
            throw new LineFormatException("ожидается " + FIELDS + " поля через «;», получено " + p.length);
        }
        return new ClientDraft(lineNumber, p[0].trim(), p[1].trim(), p[2].trim());
    }
}
