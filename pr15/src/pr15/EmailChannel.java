package pr15;

/** Email: адрес с одним @ и точкой в доменной части. */
public class EmailChannel implements NotificationChannel {
    @Override public ChannelType type() { return ChannelType.EMAIL; }
    @Override public boolean supports(NotificationRequest r) { return r.recipient().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"); }
    @Override public String rejectionReason(NotificationRequest r) { return "некорректный email «" + r.recipient() + "»"; }
    @Override public NotificationResult send(NotificationRequest r) { return NotificationResult.sent(type(), "письмо для " + r.recipient()); }
}
