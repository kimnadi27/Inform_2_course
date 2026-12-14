package pr10;

/** Экспресс: (500 + 40 руб./км) × 1.5, но не меньше 900 руб.; вес до 10 кг, до 30 км. */
public class ExpressPolicy implements DeliveryPolicy {
    static final double BASE = 500, PER_KM = 40, URGENCY = 1.5, MIN_COST = 900, MAX_WEIGHT = 10, MAX_DISTANCE = 30;

    @Override public boolean supports(DeliveryRequest r) { return r.weightKg() <= MAX_WEIGHT && r.distanceKm() <= MAX_DISTANCE; }
    @Override public double calculateCost(DeliveryRequest r) { return Money.round(Math.max(MIN_COST, (BASE + PER_KM * r.distanceKm()) * URGENCY)); }
    @Override public String limits() { return "экспресс: вес до 10 кг и расстояние до 30 км"; }
}
