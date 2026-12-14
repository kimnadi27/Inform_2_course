package pr10;

import java.util.EnumMap;
import java.util.Map;

/** Фабрика только выбирает реализацию по типу; формул расчёта здесь нет. */
public class DeliveryPolicyFactory {
    private final Map<DeliveryType, DeliveryPolicy> policies = new EnumMap<>(DeliveryType.class);

    public DeliveryPolicyFactory() {
        policies.put(DeliveryType.PICKUP, new PickupPolicy());
        policies.put(DeliveryType.STANDARD, new StandardCourierPolicy());
        policies.put(DeliveryType.EXPRESS, new ExpressPolicy());
        policies.put(DeliveryType.TRANSPORT_COMPANY, new TransportCompanyPolicy());
    }

    public DeliveryPolicy get(DeliveryType type) {
        DeliveryPolicy policy = policies.get(type);
        if (policy == null) {
            throw new IllegalArgumentException("для способа " + type + " нет реализации DeliveryPolicy");
        }
        return policy;
    }
}
