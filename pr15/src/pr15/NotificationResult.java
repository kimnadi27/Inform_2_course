package pr15;

/** Итог отправки: успех или ошибка валидации с причиной. */
public record NotificationResult(boolean success, ChannelType channel, String details) {
    public static NotificationResult sent(ChannelType c, String details) { return new NotificationResult(true, c, details); }
    public static NotificationResult rejected(ChannelType c, String reason) { return new NotificationResult(false, c, reason); }
    @Override public String toString() { return (success ? "отправлено [" : "отклонено [") + channel + "] " + details; }
}
