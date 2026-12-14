package pr10;

/** Единый контракт способа доставки. */
public interface DeliveryPolicy {
    /** Может ли способ выполнить доставку с такими параметрами. */
    boolean supports(DeliveryRequest request);

    /** Стоимость в рублях; вызывается только для поддерживаемого запроса. */
    double calculateCost(DeliveryRequest request);

    /** Человекочитаемое описание ограничений — для сообщения об отказе. */
    String limits();
}
