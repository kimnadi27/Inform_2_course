package pr10;

/** Расчёт стоимости без ветвлений по конкретным способам доставки. */
public class DeliveryService {
    private final DeliveryPolicyFactory factory;

    public DeliveryService(DeliveryPolicyFactory factory) {
        this.factory = factory;
    }

    public double calculate(DeliveryRequest request) {
        DeliveryPolicy policy = factory.get(request.type());
        if (!policy.supports(request)) {
            throw new DeliveryNotPossibleException("доставка невозможна: " + policy.limits()
                    + " (вес " + request.weightKg() + " кг, расстояние " + request.distanceKm() + " км)");
        }
        return policy.calculateCost(request);
    }
}
