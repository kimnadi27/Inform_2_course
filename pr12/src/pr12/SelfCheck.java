package pr12;

import java.util.ArrayList;
import java.util.List;

/** Самопроверка аналитики. */
public class SelfCheck {
    private static int passed, failed;

    public static void main(String[] args) {
        SalesAnalyticsService s = new SalesAnalyticsService();
        List<Sale> sales = new ArrayList<>(List.of(
                new Sale("S1", "Иванов", "Москва", 39_999.99),
                new Sale("S2", "Петров", "Москва", 40_000.00),
                new Sale("S3", "Иванов", "Казань", 75_000),
                new Sale("S4", "Петров", "Казань", 75_000),
                new Sale("S5", "Сидоров", "Москва", 3_000)));
        List<Sale> copy = List.copyOf(sales);

        expect("типовой topSales(2): S3, S4 (равные суммы, вторичная сортировка по id)",
                ids(s.topSales(sales, 2)).equals("S3,S4"), ids(s.topSales(sales, 2)));
        expect("граница 40 000.00 — крупная (включается)", s.isLarge(sales.get(1)), "S2 крупная");
        expect("граница 39 999.99 — не крупная", !s.isLarge(sales.get(0)), "S1 не крупная");
        expect("topSales(10) возвращает только 3 крупные", s.topSales(sales, 10).size() == 3, ids(s.topSales(sales, 10)));
        expect("topSales(0) — пустой список", s.topSales(sales, 0).isEmpty(), "[]");
        expectError("topSales(-1) — ошибка", () -> s.topSales(sales, -1));
        expect("maxSale на пустом списке — Optional.empty", s.maxSale(List.of()).isEmpty(), "Optional.empty");
        expect("maxSale на данных", s.maxSale(sales).map(x -> x.amount() == 75_000).orElse(false), s.maxSale(sales).toString());
        expect("totalsByManager stream = императивный вариант",
                s.totalsByManager(sales).equals(s.totalsByManagerImperative(sales)), s.totalsByManager(sales).toString());
        expect("averageByRegion Москва", Math.abs(s.averageByRegion(sales, "Москва") - 27_666.663333) < 0.001, String.valueOf(s.averageByRegion(sales, "Москва")));
        expect("averageByRegion неизвестного региона = 0.0", s.averageByRegion(sales, "Тула") == 0.0, "0.0");
        expect("исходный список не изменён", sales.equals(copy), "порядок и состав сохранены");
        expectError("пустой менеджер", () -> new Sale("S9", " ", "Москва", 1));
        expectError("сумма 0", () -> new Sale("S9", "А", "Москва", 0));
        expectError("null вместо списка", () -> s.largeSales(null));
        expect("largeSales без побочного эффекта", s.largeSales(sales).size() == 3, ids(s.largeSales(sales)));
        System.out.println("\nИтог SelfCheck: пройдено " + passed + ", ошибок " + failed);
        if (failed > 0) System.exit(1);
    }

    private static String ids(List<Sale> l) { return String.join(",", l.stream().map(Sale::id).toList()); }
    private static void expect(String n, boolean ok, String info) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "[OK]   " : "[FAIL] ") + n + " -> " + info);
    }
    private static void expectError(String n, Runnable r) {
        try { r.run(); expect(n, false, "нет исключения"); } catch (IllegalArgumentException e) { expect(n, true, e.getMessage()); }
    }
}
