package pr10;

/** Стандартный курьер: 300 руб. + 25 руб./км + 15 руб./кг; вес до 20 кг, до 50 км. */
public class StandardCourierPolicy implements DeliveryPolicy {
    static final double BASE = 300, PER_KM = 25, PER_KG = 15, MAX_WEIGHT = 20, MAX_DISTANCE = 50;

    @Override public boolean supports(DeliveryRequest r) { return r.weightKg() <= MAX_WEIGHT && r.distanceKm() <= MAX_DISTANCE; }
    @Override public double calculateCost(DeliveryRequest r) { return Money.round(BASE + PER_KM * r.distanceKm() + PER_KG * r.weightKg()); }
    @Override public String limits() { return "курьер: вес до 20 кг и расстояние до 50 км"; }
}
