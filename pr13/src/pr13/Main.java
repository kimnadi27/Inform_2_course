package pr13;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Бронирования из data/sample.csv: roomId;start;end (ISO-формат). Текущее время фиксировано. */
public class Main {
    public static void main(String[] args) throws Exception {
        Clock clock = Clock.fixed(LocalDateTime.of(2026, 12, 1, 9, 0).atZone(ZoneId.of("Europe/Moscow")).toInstant(), ZoneId.of("Europe/Moscow"));
        BookingService service = new BookingService(new BookingRepository(), clock);
        List<String> lines = Files.readAllLines(Path.of(args.length > 0 ? args[0] : "data/sample.csv"), StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            String[] p = lines.get(i).split(";", -1);
            String res;
            try {
                if (p.length != 3) throw new IllegalArgumentException("ожидается 3 поля");
                Booking b = service.book(p[0].trim(), LocalDateTime.parse(p[1].trim()), LocalDateTime.parse(p[2].trim()));
                res = "создано " + b.id() + ", длительность " + b.duration().toMinutes() + " мин";
            } catch (DateTimeParseException e) {
                res = "ошибка: неверный формат даты-времени";
            } catch (BookingConflictException e) {
                res = "конфликт с " + e.getConflictingId() + ": " + e.getMessage();
            } catch (IllegalArgumentException e) {
                res = "ошибка: " + e.getMessage();
            }
            System.out.println("строка " + (i + 1) + " [" + lines.get(i) + "] -> " + res);
        }
    }
}
