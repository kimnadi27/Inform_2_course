package pr10;

/** Самовывоз: бесплатно, вес до 30 кг, расстояние не учитывается. */
public class PickupPolicy implements DeliveryPolicy {
    static final double MAX_WEIGHT = 30;

    @Override public boolean supports(DeliveryRequest r) { return r.weightKg() <= MAX_WEIGHT; }
    @Override public double calculateCost(DeliveryRequest r) { return 0.0; }
    @Override public String limits() { return "самовывоз возможен для веса до 30 кг"; }
}
