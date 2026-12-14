package pr10;

/** Доставка выбранным способом невозможна при заданных параметрах. */
public class DeliveryNotPossibleException extends RuntimeException {
    public DeliveryNotPossibleException(String message) { super(message); }
}
