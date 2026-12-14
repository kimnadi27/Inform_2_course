package pr12;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Демонстрация аналитики на data/sample.csv. */
public class Main {
    public static void main(String[] args) throws Exception {
        List<String> errors = new ArrayList<>();
        List<Sale> sales = SalesCsv.load(Path.of(args.length > 0 ? args[0] : "data/sample.csv"), errors);
        SalesAnalyticsService s = new SalesAnalyticsService();
        System.out.println("Загружено продаж: " + sales.size() + ", ошибочных строк: " + errors.size());
        errors.forEach(e -> System.out.println("  " + e));
        System.out.println("Топ-3 крупных: " + s.topSales(sales, 3));
        System.out.println("Максимальная: " + s.maxSale(sales).map(Sale::toString).orElse("нет продаж"));
        System.out.println("Итоги по менеджерам: " + s.totalsByManager(sales));
        System.out.printf("Среднее по региону Москва: %.2f%n", s.averageByRegion(sales, "Москва"));
    }
}
