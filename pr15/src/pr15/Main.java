package pr15;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Точка сборки зависимостей и обработка data/sample.csv: channel;recipient;text. */
public class Main {
    public static NotificationService createService() {
        ChannelFactory factory = new ChannelFactory(List.of(
                new EmailChannel(), new SmsChannel(), new InternalChannel(), new PushChannel()));
        return new NotificationService(factory);
    }

    public static void main(String[] args) throws Exception {
        NotificationService service = createService();
        List<String> lines = Files.readAllLines(Path.of(args.length > 0 ? args[0] : "data/sample.csv"), StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            String[] p = lines.get(i).split(";", -1);
            NotificationResult r;
            if (p.length != 3) {
                r = NotificationResult.rejected(null, "ожидается 3 поля");
            } else {
                ChannelType type = null;
                try { type = ChannelType.valueOf(p[0].trim().toUpperCase()); } catch (IllegalArgumentException ignored) { }
                r = type == null ? NotificationResult.rejected(null, "неизвестный канал «" + p[0].trim() + "»")
                        : service.notify(new NotificationRequest(type, p[1].trim(), p[2].trim()));
            }
            System.out.println("строка " + (i + 1) + " -> " + r);
        }
    }
}
