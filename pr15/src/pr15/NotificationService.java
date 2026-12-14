package pr15;

/**
 * Сервис уведомлений: проверяет общие данные, выбирает канал через фабрику
 * и вызывает его через интерфейс. Детали каналов ему неизвестны.
 * Автор: Бараев Роман Олегович, группа ЭФБО-04-25.
 */
public class NotificationService {
    private final ChannelFactory factory;

    public NotificationService(ChannelFactory factory) {
        this.factory = factory;
    }

    public NotificationResult notify(NotificationRequest request) {
        String commonError = validateCommon(request);
        if (commonError != null) {
            return NotificationResult.rejected(request == null ? null : request.channel(), commonError);
        }
        NotificationChannel channel;
        try {
            channel = factory.get(request.channel());
        } catch (IllegalArgumentException e) {
            return NotificationResult.rejected(request.channel(), e.getMessage());
        }
        if (!channel.supports(request)) {
            return NotificationResult.rejected(request.channel(), channel.rejectionReason(request));
        }
        return channel.send(request);
    }

    /** A1: общие проверки — запрос, канал, адресат и непустой текст. */
    private static String validateCommon(NotificationRequest r) {
        if (r == null) return "запрос не задан";
        if (r.channel() == null) return "канал не указан";
        if (r.recipient() == null || r.recipient().isBlank()) return "адресат не указан";
        if (r.text() == null || r.text().isBlank()) return "текст уведомления пуст";
        return null;
    }
}
