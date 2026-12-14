package pr10;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/** Расчёт доставки по строкам data/sample.csv: type;weightKg;distanceKm. */
public class Main {
    public static void main(String[] args) throws IOException {
        DeliveryService service = new DeliveryService(new DeliveryPolicyFactory());
        List<String> lines = Files.readAllLines(Path.of(args.length > 0 ? args[0] : "data/sample.csv"), StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            System.out.println("строка " + (i + 1) + " [" + lines.get(i) + "] -> " + process(service, lines.get(i)));
        }
    }

    static String process(DeliveryService service, String line) {
        try {
            String[] p = line.split(";", -1);
            if (p.length != 3) throw new IllegalArgumentException("ожидается 3 поля");
            DeliveryType type;
            try { type = DeliveryType.valueOf(p[0].trim().toUpperCase()); }
            catch (IllegalArgumentException e) { throw new IllegalArgumentException("неизвестный способ доставки «" + p[0].trim() + "»"); }
            DeliveryRequest r = new DeliveryRequest(type, Double.parseDouble(p[1].trim()), Double.parseDouble(p[2].trim()));
            return String.format(Locale.ROOT, "%.2f руб.", service.calculate(r));
        } catch (NumberFormatException e) {
            return "ошибка: вес и расстояние должны быть числами";
        } catch (IllegalArgumentException | DeliveryNotPossibleException e) {
            return "ошибка: " + e.getMessage();
        }
    }
}
