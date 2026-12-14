package pr15;

/** Общий контракт канала. Каждый канал сам проверяет своего адресата. */
public interface NotificationChannel {
    ChannelType type();

    /** Поддерживает ли канал адресата и содержимое запроса. */
    boolean supports(NotificationRequest request);

    /** Причина, по которой запрос не поддерживается (для сообщения пользователю). */
    String rejectionReason(NotificationRequest request);

    NotificationResult send(NotificationRequest request);
}
