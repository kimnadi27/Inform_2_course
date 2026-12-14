package pr15;

/** SMS: номер в формате +7XXXXXXXXXX, текст до 160 символов. */
public class SmsChannel implements NotificationChannel {
    static final int MAX_LENGTH = 160;
    @Override public ChannelType type() { return ChannelType.SMS; }
    @Override public boolean supports(NotificationRequest r) { return r.recipient().matches("\\+7\\d{10}") && r.text().length() <= MAX_LENGTH; }
    @Override public String rejectionReason(NotificationRequest r) {
        return r.text().length() > MAX_LENGTH ? "SMS длиннее 160 символов" : "номер должен быть в формате +7XXXXXXXXXX: «" + r.recipient() + "»";
    }
    @Override public NotificationResult send(NotificationRequest r) { return NotificationResult.sent(type(), "SMS на " + r.recipient()); }
}
