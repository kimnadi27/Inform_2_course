package pr09;

import java.util.Objects;

/** Карточка складской позиции. Равенство определяется инвентарным кодом. */
public final class StockItem {
    private final String code;
    private final String name;
    private final Category category;
    private int quantity;

    public StockItem(String code, String name, Category category) {
        if (code == null || code.isBlank()) throw new IllegalArgumentException("инвентарный код не может быть пустым");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("наименование не может быть пустым");
        if (category == null) throw new IllegalArgumentException("категория не задана");
        this.code = code.trim();
        this.name = name.trim();
        this.category = category;
    }

    void increase(int amount) {
        requirePositive(amount);
        quantity += amount;
    }

    void decrease(int amount) {
        requirePositive(amount);
        if (amount > quantity) {
            throw new IllegalStateException("остаток " + code + " не может стать отрицательным: есть " + quantity + ", запрошено " + amount);
        }
        quantity -= amount;
    }

    private static void requirePositive(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("количество операции должно быть положительным, получено " + amount);
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public int getQuantity() { return quantity; }

    @Override public boolean equals(Object o) { return o instanceof StockItem s && code.equals(s.code); }
    @Override public int hashCode() { return Objects.hash(code); }
    @Override public String toString() { return code + " " + name + " [" + category + "] = " + quantity; }
}
