package pr09;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Выполняет операции из data/sample.csv: operation;code;quantity. */
public class Main {
    public static void main(String[] args) throws IOException {
        Warehouse w = new Warehouse();
        w.register(new StockItem("INV-001", "Ноутбук ThinkPad", Category.LAPTOP));
        w.register(new StockItem("INV-002", "Монитор 27\"", Category.MONITOR));
        w.register(new StockItem("INV-003", "Мышь", Category.PERIPHERAL));
        w.register(new StockItem("INV-004", "Клавиатура", Category.PERIPHERAL));
        List<String> lines = Files.readAllLines(Path.of(args.length > 0 ? args[0] : "data/sample.csv"), StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            String[] p = lines.get(i).split(";", -1);
            String res;
            try {
                if (p.length != 3) throw new IllegalArgumentException("ожидается 3 поля");
                int q = Integer.parseInt(p[2].trim());
                switch (p[0].trim()) {
                    case "receive" -> w.receive(p[1], q);
                    case "issue" -> w.issue(p[1], q);
                    default -> throw new IllegalArgumentException("неизвестная операция " + p[0]);
                }
                res = "выполнено, остаток " + w.quantityOf(p[1]);
            } catch (NumberFormatException e) {
                res = "ошибка: количество не является целым числом";
            } catch (IllegalArgumentException | IllegalStateException e) {
                res = "ошибка: " + e.getMessage();
            }
            System.out.println("строка " + (i + 1) + " [" + lines.get(i) + "] -> " + res);
        }
        System.out.println("Сводка по категориям: " + w.totalsByCategory());
        System.out.println("Категории на складе: " + w.presentCategories());
        System.out.println("Периферия: " + w.findByCategory(Category.PERIPHERAL));
        System.out.println("Движений в журнале: " + w.getMovements().size());
    }
}
