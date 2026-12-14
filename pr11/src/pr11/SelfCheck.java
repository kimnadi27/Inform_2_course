package pr11;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Самопроверка импорта на временных файлах. */
public class SelfCheck {
    private static int passed, failed;

    public static void main(String[] args) throws Exception {
        run("типовая строка принимается", "7701234567;ООО Ромашка;info@romashka.ru", 1, 0, "");
        run("ИНН 12 цифр принимается", "770123456789;ИП Петров;p@mail.ru", 1, 0, "");
        run("ИНН 9 цифр (нижняя граница исключается)", "770123456;ООО А;a@b.ru", 0, 1, "10 или 12 цифр");
        run("ИНН 11 цифр (между границами)", "77012345678;ООО А;a@b.ru", 0, 1, "10 или 12 цифр");
        run("ИНН 13 цифр (верхняя граница исключается)", "7701234567890;ООО А;a@b.ru", 0, 1, "10 или 12 цифр");
        run("email с двумя @", "7701234567;ООО А;a@@b.ru", 0, 1, "email");
        run("email без левой части", "7701234567;ООО А;@b.ru", 0, 1, "email");
        run("пустое наименование (вариант 7)", "7701234567; ;a@b.ru", 0, 1, "наименование клиента обязательно");
        run("наименование 40 символов (граница включается)", "7701234567;" + "Н".repeat(40) + ";a@b.ru", 1, 0, "");
        run("наименование 41 символ (граница исключается)", "7701234567;" + "Н".repeat(41) + ";a@b.ru", 0, 1, "длиннее 40");
        run("пустая строка", "", 0, 1, "пустая строка");
        run("неверное число полей", "7701234567;ООО А", 0, 1, "получено 2");
        run("дубликат ИНН: вторая строка отклоняется",
                "7701234567;ООО А;a@b.ru\n7701234567;ООО Б;b@b.ru", 1, 1, "дубликат ИНН");
        run("ошибка строки не останавливает импорт",
                "bad\n7701234567;ООО А;a@b.ru\n12;X;x\n500100732259;ИП Б;b@c.ru", 2, 2, "строка 2");

        try {
            importer().importFile(Path.of("data/no_such_file.csv"));
            report("отсутствующий файл", false, "исключение не выброшено");
        } catch (ImportFailedException e) {
            report("отсутствующий файл прерывает импорт целиком", true, e.getMessage());
        }
        System.out.println("\nИтог SelfCheck: пройдено " + passed + ", ошибок " + failed);
        if (failed > 0) System.exit(1);
    }

    private static ClientImporter importer() {
        return new ClientImporter(new ClientCsvParser(), new ClientValidator(), new ClientRepository());
    }

    private static void run(String name, String body, int accepted, int rejected, String errorPart) throws IOException {
        Path tmp = Files.createTempFile("clients", ".csv");
        Files.writeString(tmp, "inn;name;email\n" + body + "\n", StandardCharsets.UTF_8);
        try {
            ImportResult r = importer().importFile(tmp);
            boolean ok = r.getAccepted() == accepted && r.getRejected() == rejected
                    && (errorPart.isEmpty() || r.toString().contains(errorPart));
            report(name, ok, r.toString().replace("\n", " |"));
        } catch (ImportFailedException e) {
            report(name, false, e.getMessage());
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    private static void report(String n, boolean ok, String info) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "[OK]   " : "[FAIL] ") + n + " -> " + info);
    }
}
