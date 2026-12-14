package pr15;

/**
 * Вариант 7 — новый канал: push-уведомление в мобильное приложение.
 * Адресат — токен устройства (не короче 16 символов, буквы/цифры/дефис),
 * текст push-уведомления не длиннее 40 символов (параметр варианта).
 */
public class PushChannel implements NotificationChannel {
    /** Параметр варианта 7: максимальная длина текста push-уведомления. */
    static final int MAX_TEXT_LENGTH = 40;

    @Override public ChannelType type() { return ChannelType.PUSH; }
    @Override public boolean supports(NotificationRequest r) {
        return r.recipient().matches("[A-Za-z0-9-]{16,}") && r.text().length() <= MAX_TEXT_LENGTH;
    }
    @Override public String rejectionReason(NotificationRequest r) {
        return r.text().length() > MAX_TEXT_LENGTH
                ? "текст push длиннее " + MAX_TEXT_LENGTH + " символов: " + r.text().length()
                : "некорректный токен устройства «" + r.recipient() + "»";
    }
    @Override public NotificationResult send(NotificationRequest r) { return NotificationResult.sent(type(), "push на устройство " + r.recipient()); }
}
