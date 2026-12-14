package pr15;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Фабрика только выбирает канал по типу и ничего не отправляет. */
public class ChannelFactory {
    private final Map<ChannelType, NotificationChannel> channels = new EnumMap<>(ChannelType.class);

    /** Каналы передаются снаружи: новый канал регистрируется без правки фабрики. */
    public ChannelFactory(List<NotificationChannel> available) {
        for (NotificationChannel c : available) {
            if (channels.putIfAbsent(c.type(), c) != null) {
                throw new IllegalArgumentException("канал " + c.type() + " зарегистрирован дважды");
            }
        }
    }

    public NotificationChannel get(ChannelType type) {
        NotificationChannel c = channels.get(type);
        if (c == null) throw new IllegalArgumentException("канал " + type + " не зарегистрирован");
        return c;
    }
}
