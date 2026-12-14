package pr10;

/**
 * Вариант 7 — четвёртый способ: транспортная компания.
 * Стоимость = 400 руб. + 40 руб./км × расстояние + 5 руб./кг; вес до 1000 кг, расстояние 10..5000 км.
 */
public class TransportCompanyPolicy implements DeliveryPolicy {
    /** Параметр варианта 7: стоимость километра 40 руб. */
    static final double PER_KM = 40;
    static final double BASE = 400, PER_KG = 5, MAX_WEIGHT = 1000, MIN_DISTANCE = 10, MAX_DISTANCE = 5000;

    @Override public boolean supports(DeliveryRequest r) {
        return r.weightKg() <= MAX_WEIGHT && r.distanceKm() >= MIN_DISTANCE && r.distanceKm() <= MAX_DISTANCE;
    }
    @Override public double calculateCost(DeliveryRequest r) { return Money.round(BASE + PER_KM * r.distanceKm() + PER_KG * r.weightKg()); }
    @Override public String limits() { return "транспортная компания: вес до 1000 кг, расстояние от 10 до 5000 км"; }
}
