package pr10;

/** Параметры доставки: тип, вес в кг, расстояние в км. */
public record DeliveryRequest(DeliveryType type, double weightKg, double distanceKm) {
    public DeliveryRequest {
        if (type == null) throw new IllegalArgumentException("способ доставки не задан");
        if (!(weightKg > 0)) throw new IllegalArgumentException("вес должен быть положительным, получено " + weightKg);
        if (distanceKm < 0 || Double.isNaN(distanceKm)) throw new IllegalArgumentException("расстояние не может быть отрицательным, получено " + distanceKm);
    }
}
