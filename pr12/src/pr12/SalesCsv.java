package pr12;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Загрузка продаж из CSV id;manager;region;amount с пропуском ошибочных строк. */
public final class SalesCsv {
    private SalesCsv() { }

    public static List<Sale> load(Path path, List<String> errors) throws IOException {
        List<Sale> sales = new ArrayList<>();
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            String[] p = lines.get(i).split(";", -1);
            try {
                if (p.length != 4) throw new IllegalArgumentException("ожидается 4 поля, получено " + p.length);
                sales.add(new Sale(p[0].trim(), p[1].trim(), p[2].trim(), Double.parseDouble(p[3].trim())));
            } catch (NumberFormatException e) {
                errors.add("строка " + (i + 1) + ": сумма «" + p[3].trim() + "» не является числом");
            } catch (IllegalArgumentException e) {
                errors.add("строка " + (i + 1) + ": " + e.getMessage());
            }
        }
        return sales;
    }
}
