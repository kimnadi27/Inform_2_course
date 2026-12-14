package pr12;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Аналитика продаж без изменения исходной коллекции.
 * Автор: Бараев Роман Олегович, группа ЭФБО-04-25. Вариант 7: порог крупной сделки 40 000 руб.
 */
public class SalesAnalyticsService {
    /** Вариант 7: сделка считается крупной при сумме от 40 000 руб. включительно. */
    public static final double LARGE_SALE_THRESHOLD = 40_000.0;

    /** Сортировка по двум полям: сумма по убыванию, при равенстве — id по возрастанию. */
    public static final Comparator<Sale> BY_AMOUNT_DESC_THEN_ID =
            Comparator.comparingDouble(Sale::amount).reversed().thenComparing(Sale::id);

    public boolean isLarge(Sale sale) {
        return sale.amount() >= LARGE_SALE_THRESHOLD;
    }

    /** N крупнейших крупных сделок: filter -> sorted -> limit. */
    public List<Sale> topSales(List<Sale> sales, int n) {
        if (n < 0) throw new IllegalArgumentException("n не может быть отрицательным: " + n);
        return safe(sales).stream()
                .filter(this::isLarge)
                .sorted(BY_AMOUNT_DESC_THEN_ID)
                .limit(n)
                .toList();
    }

    /** Все крупные сделки — без побочного эффекта: результат собирается коллектором. */
    public List<Sale> largeSales(List<Sale> sales) {
        return safe(sales).stream().filter(this::isLarge).toList();
    }

    /** Максимальная продажа; для пустого списка — Optional.empty(). */
    public Optional<Sale> maxSale(List<Sale> sales) {
        return safe(sales).stream().max(Comparator.comparingDouble(Sale::amount));
    }

    /** Сумма продаж по менеджерам — новый отсортированный Map. */
    public Map<String, Double> totalsByManager(List<Sale> sales) {
        Map<String, Double> totals = safe(sales).stream()
                .collect(Collectors.groupingBy(Sale::manager, TreeMap::new, Collectors.summingDouble(Sale::amount)));
        totals.replaceAll((manager, sum) -> roundMoney(sum));
        return totals;
    }

    /** Тот же расчёт императивно — для сравнения читаемости в отчёте. */
    public Map<String, Double> totalsByManagerImperative(List<Sale> sales) {
        Map<String, Double> totals = new HashMap<>();
        for (Sale s : safe(sales)) {
            Double current = totals.get(s.manager());
            totals.put(s.manager(), current == null ? s.amount() : current + s.amount());
        }
        Map<String, Double> sorted = new TreeMap<>();
        for (Map.Entry<String, Double> e : totals.entrySet()) {
            sorted.put(e.getKey(), roundMoney(e.getValue()));
        }
        return sorted;
    }

    private static double roundMoney(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    /** Средняя сумма по региону; если продаж региона нет — 0.0. */
    public double averageByRegion(List<Sale> sales, String region) {
        Objects.requireNonNull(region, "регион не задан");
        return safe(sales).stream()
                .filter(s -> s.region().equalsIgnoreCase(region.trim()))
                .mapToDouble(Sale::amount)
                .average()
                .orElse(0.0);
    }

    private static List<Sale> safe(List<Sale> sales) {
        if (sales == null) throw new IllegalArgumentException("список продаж не задан");
        return sales;
    }
}
