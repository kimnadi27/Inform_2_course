package pr15;

/** Запрос на отправку: канал, адресат и текст. */
public record NotificationRequest(ChannelType channel, String recipient, String text) { }
