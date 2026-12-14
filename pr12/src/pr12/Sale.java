package pr12;

/** Продажа: id, менеджер, регион, сумма. Неизменяемый объект. */
public record Sale(String id, String manager, String region, double amount) {
    public Sale {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id продажи пуст");
        if (manager == null || manager.isBlank()) throw new IllegalArgumentException("менеджер не указан");
        if (region == null || region.isBlank()) throw new IllegalArgumentException("регион не указан");
        if (!(amount > 0) || Double.isInfinite(amount)) throw new IllegalArgumentException("сумма должна быть положительной, получено " + amount);
    }
}
