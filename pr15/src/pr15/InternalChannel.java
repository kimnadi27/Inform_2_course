package pr15;

/** Внутренний канал: адресат — табельный идентификатор вида U-123. */
public class InternalChannel implements NotificationChannel {
    @Override public ChannelType type() { return ChannelType.INTERNAL; }
    @Override public boolean supports(NotificationRequest r) { return r.recipient().matches("U-\\d+"); }
    @Override public String rejectionReason(NotificationRequest r) { return "внутренний адресат должен иметь вид U-<число>: «" + r.recipient() + "»"; }
    @Override public NotificationResult send(NotificationRequest r) { return NotificationResult.sent(type(), "сообщение в ленту " + r.recipient()); }
}
