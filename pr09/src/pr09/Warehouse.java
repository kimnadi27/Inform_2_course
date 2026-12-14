package pr09;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Склад: позиции в Map по уникальному инвентарному коду, журнал движений в List.
 * Автор: Бараев Роман Олегович, группа ЭФБО-04-25. Вариант 7: минимальный резерв 40 единиц.
 */
public class Warehouse {
    /** Вариант 7: выдача не может опустить остаток ниже 40 единиц. Единственное место правила. */
    public static final int MIN_RESERVE = 40;

    private final Map<String, StockItem> items = new LinkedHashMap<>();
    private final List<StockMovement> movements = new ArrayList<>();

    /** Регистрация новой карточки; код должен быть уникальным. */
    public void register(StockItem item) {
        if (items.putIfAbsent(item.getCode(), item) != null) {
            throw new IllegalArgumentException("позиция с кодом " + item.getCode() + " уже существует");
        }
    }

    public void receive(String code, int quantity) {
        StockItem item = require(code);
        item.increase(quantity);
        movements.add(new StockMovement(item.getCode(), MovementType.RECEIVE, quantity));
    }

    public void issue(String code, int quantity) {
        StockItem item = require(code);
        if (quantity > 0 && item.getQuantity() - quantity < MIN_RESERVE) {
            throw new IllegalStateException("выдача " + quantity + " шт. по " + code + " нарушает резерв " + MIN_RESERVE
                    + " шт.: остаток " + item.getQuantity() + ", доступно к выдаче " + Math.max(0, item.getQuantity() - MIN_RESERVE));
        }
        item.decrease(quantity);
        movements.add(new StockMovement(item.getCode(), MovementType.ISSUE, quantity));
    }

    /** Поиск за O(1) через Map, без линейного перебора. */
    private StockItem require(String code) {
        StockItem item = code == null ? null : items.get(code.trim());
        if (item == null) {
            throw new IllegalArgumentException("позиция с кодом «" + code + "» не найдена");
        }
        return item;
    }

    /** Новый список: изменение результата не влияет на склад. */
    public List<StockItem> findByCategory(Category category) {
        List<StockItem> result = new ArrayList<>();
        for (StockItem item : items.values()) {
            if (item.getCategory() == category) result.add(item);
        }
        return result;
    }

    /** Сводка количества по категориям (новая карта). */
    public Map<Category, Integer> totalsByCategory() {
        Map<Category, Integer> totals = new EnumMap<>(Category.class);
        for (StockItem item : items.values()) {
            totals.merge(item.getCategory(), item.getQuantity(), Integer::sum);
        }
        return totals;
    }

    /** Уникальный перечень категорий, которые реально есть на складе. */
    public Set<Category> presentCategories() {
        Set<Category> result = EnumSet.noneOf(Category.class);
        for (StockItem item : items.values()) result.add(item.getCategory());
        return result;
    }

    public int quantityOf(String code) { return require(code).getQuantity(); }
    public List<StockMovement> getMovements() { return Collections.unmodifiableList(movements); }
}
