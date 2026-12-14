package pr09;

import java.util.List;
import java.util.Map;

/** Самопроверка склада. */
public class SelfCheck {
    private static int passed, failed;

    public static void main(String[] args) {
        Warehouse w = fresh();
        w.receive("A1", 60);
        w.issue("A1", 15);
        expect("типовые приход 60 и выдача 15", w.quantityOf("A1") == 45 && w.getMovements().size() == 2, "остаток " + w.quantityOf("A1"));

        Warehouse b = fresh(); b.receive("A1", 55);
        b.issue("A1", 15);
        expect("выдача до остатка ровно 40 (граница резерва включается)", b.quantityOf("A1") == 40, "остаток " + b.quantityOf("A1"));
        expectState("выдача 1 шт. при остатке 40 запрещена резервом", () -> b.issue("A1", 1));
        expect("после отказа остаток и журнал не изменились", b.quantityOf("A1") == 40 && b.getMovements().size() == 2, "остаток " + b.quantityOf("A1"));
        Warehouse c = fresh(); c.receive("A1", 5);
        expectState("выдача больше остатка (отрицательный остаток)", () -> c.issue("A1", 6));
        expectArg("количество 0 отклоняется", () -> fresh().receive("A1", 0));
        expectArg("отрицательное количество отклоняется", () -> fresh().receive("A1", -3));
        expectArg("неизвестный код", () -> fresh().receive("ZZZ", 1));
        expectArg("пустой код", () -> fresh().receive(" ", 1));
        expectArg("повторная регистрация кода", () -> fresh().register(new StockItem("A1", "Дубль", Category.LAPTOP)));

        Warehouse s = fresh(); s.receive("A1", 12); s.receive("B1", 20); s.receive("B2", 3);
        Map<Category, Integer> totals = s.totalsByCategory();
        expect("сводка по категориям", totals.get(Category.LAPTOP) == 12 && totals.get(Category.PERIPHERAL) == 23, totals.toString());
        List<StockItem> found = s.findByCategory(Category.PERIPHERAL);
        found.clear();
        expect("изменение результата поиска не влияет на склад", s.findByCategory(Category.PERIPHERAL).size() == 2, "размер " + s.findByCategory(Category.PERIPHERAL).size());
        expect("Set категорий без повторов", s.presentCategories().size() == 2, s.presentCategories().toString());
        expect("журнал движений нельзя изменить снаружи", unmodifiable(s), "UnsupportedOperationException");
        expect("equals по коду", new StockItem("X", "a", Category.LAPTOP).equals(new StockItem("X", "b", Category.MONITOR)), "равны");

        System.out.println("\nИтог SelfCheck: пройдено " + passed + ", ошибок " + failed);
        if (failed > 0) System.exit(1);
    }

    private static Warehouse fresh() {
        Warehouse w = new Warehouse();
        w.register(new StockItem("A1", "Ноутбук", Category.LAPTOP));
        w.register(new StockItem("B1", "Мышь", Category.PERIPHERAL));
        w.register(new StockItem("B2", "Клавиатура", Category.PERIPHERAL));
        return w;
    }

    private static boolean unmodifiable(Warehouse w) {
        try { w.getMovements().clear(); return false; } catch (UnsupportedOperationException e) { return true; }
    }
    private static void expect(String n, boolean ok, String info) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "[OK]   " : "[FAIL] ") + n + " -> " + info);
    }
    private static void expectArg(String n, Runnable r) {
        try { r.run(); expect(n, false, "нет исключения"); } catch (IllegalArgumentException e) { expect(n, true, "IllegalArgumentException: " + e.getMessage()); }
    }
    private static void expectState(String n, Runnable r) {
        try { r.run(); expect(n, false, "нет исключения"); } catch (IllegalStateException e) { expect(n, true, "IllegalStateException: " + e.getMessage()); }
    }
}
