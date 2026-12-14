package pr13;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Самопроверка интервалов. «Сейчас» = 2026-12-01 09:00. */
public class SelfCheck {
    private static int passed, failed;
    private static final ZoneId Z = ZoneId.of("Europe/Moscow");
    private static final Clock CLOCK = Clock.fixed(at(1, 9, 0).atZone(Z).toInstant(), Z);

    public static void main(String[] args) {
        BookingService s = service();
        Booking b1 = s.book("R1", at(2, 10, 0), at(2, 10, 30));
        report("типовое бронирование 10:00–10:30", b1.id().equals("B-1"), b1.toString());
        conflict("пересечение 10:15–10:45", s, at(2, 10, 15), at(2, 10, 45));
        conflict("новый интервал внутри существующего 10:05–10:25", s, at(2, 10, 5), at(2, 10, 25));
        conflict("новый интервал охватывает существующий 09:55–10:35", s, at(2, 9, 55), at(2, 10, 35));
        report("начало 10:35 после окончания 10:30 доступно", s.isAvailable("R1", at(2, 10, 35), at(2, 11, 0)), "доступно");
        report("интервал 10:40 — не конфликт", s.isAvailable("R1", at(2, 10, 40), at(2, 11, 10)), "доступно");
        report("окончание 09:50 раньше начала 10:00 — не конфликт", s.isAvailable("R1", at(2, 9, 20), at(2, 9, 50)), "доступно");
        report("соприкосновение в 10:30 разрешено", s.isAvailable("R1", at(2, 10, 30), at(2, 11, 0)), "доступно");
        report("другая комната не конфликтует", s.isAvailable("R2", at(2, 10, 0), at(2, 10, 30)), "доступно");
        report("isAvailable не меняет репозиторий", repoSize(s) == 1, "бронирований: " + repoSize(s));

        report("длительность 15 мин (нижняя граница включается)", service().isAvailable("R1", at(3, 10, 0), at(3, 10, 15)), "ok");
        error("длительность 14 мин", () -> service().book("R1", at(3, 10, 0), at(3, 10, 14)));
        report("длительность 40 мин (верхняя граница варианта 7 включается)", service().isAvailable("R1", at(3, 10, 0), at(3, 10, 40)), "ok");
        error("длительность 41 мин", () -> service().book("R1", at(3, 10, 0), at(3, 10, 41)));
        error("окончание равно началу", () -> service().book("R1", at(3, 10, 0), at(3, 10, 0)));
        error("окончание раньше начала", () -> service().book("R1", at(3, 10, 30), at(3, 10, 0)));
        error("время в прошлом относительно clockNow", () -> service().book("R1", at(1, 8, 0), at(1, 8, 30)));
        report("начало ровно в clockNow допустимо", service().isAvailable("R1", at(1, 9, 0), at(1, 9, 30)), "ok");
        error("пустая комната", () -> service().book(" ", at(3, 10, 0), at(3, 10, 30)));

        BookingService night = service();
        Booking n = night.book("R1", at(2, 23, 40), at(3, 0, 20));
        report("переход через полночь 23:40–00:20 = 40 мин", n.duration().toMinutes() == 40, n.duration().toString());
        conflict("ночное бронирование конфликтует с 00:10 следующего дня", night, at(3, 0, 10), at(3, 0, 40));
        report("10:00 другого дня не конфликтует с 10:00–10:30 (сравнение с датой)", service2().isAvailable("R1", at(3, 10, 0), at(3, 10, 30)), "доступно");

        System.out.println("\nИтог SelfCheck: пройдено " + passed + ", ошибок " + failed);
        if (failed > 0) System.exit(1);
    }

    private static BookingRepository lastRepo;
    private static BookingService service() { lastRepo = new BookingRepository(); return new BookingService(lastRepo, CLOCK); }
    private static BookingService service2() { BookingService s = service(); s.book("R1", at(2, 10, 0), at(2, 10, 30)); return s; }
    private static int repoSize(BookingService s) { return s == null ? -1 : sizeOf(s); }
    private static int sizeOf(BookingService s) {
        try {
            var f = BookingService.class.getDeclaredField("repository"); f.setAccessible(true);
            return ((BookingRepository) f.get(s)).size();
        } catch (ReflectiveOperationException e) { return -1; }
    }
    private static LocalDateTime at(int day, int h, int m) { return LocalDateTime.of(2026, 12, day, h, m); }

    private static void conflict(String n, BookingService s, LocalDateTime a, LocalDateTime b) {
        try { s.book("R1", a, b); report(n, false, "бронирование создано"); }
        catch (BookingConflictException e) { report(n, true, "конфликт с " + e.getConflictingId()); }
    }
    private static void error(String n, Runnable r) {
        try { r.run(); report(n, false, "нет исключения"); } catch (IllegalArgumentException e) { report(n, true, e.getMessage()); }
    }
    private static void report(String n, boolean ok, String info) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "[OK]   " : "[FAIL] ") + n + " -> " + info);
    }
}
