package pr15;

import java.util.List;

import static pr15.ChannelType.*;

/** Самопроверка каналов и сервиса. */
public class SelfCheck {
    private static int passed, failed;

    public static void main(String[] args) {
        NotificationService s = Main.createService();
        ok("email типовой", s.notify(req(EMAIL, "ivanov@corp.ru", "Заявка согласована")), true);
        ok("email без домена", s.notify(req(EMAIL, "ivanov@corp", "Текст")), false);
        ok("sms типовой", s.notify(req(SMS, "+79161234567", "Код 1234")), true);
        ok("sms 10 цифр после +7 обязательны", s.notify(req(SMS, "+7916123456", "Код")), false);
        ok("sms 160 символов (граница включается)", s.notify(req(SMS, "+79161234567", "x".repeat(160))), true);
        ok("sms 161 символ (граница исключается)", s.notify(req(SMS, "+79161234567", "x".repeat(161))), false);
        ok("internal типовой", s.notify(req(INTERNAL, "U-42", "Новая задача")), true);
        ok("internal неверный адресат", s.notify(req(INTERNAL, "42", "Новая задача")), false);
        ok("push 40 символов (вариант 7, граница включается)", s.notify(req(PUSH, "device-token-0001", "x".repeat(40))), true);
        ok("push 41 символ (граница исключается)", s.notify(req(PUSH, "device-token-0001", "x".repeat(41))), false);
        ok("push короткий токен", s.notify(req(PUSH, "abc", "Привет")), false);
        ok("пустой текст", s.notify(req(EMAIL, "a@b.ru", "  ")), false);
        ok("пустой адресат", s.notify(req(SMS, "", "Текст")), false);
        ok("канал не указан", s.notify(req(null, "a@b.ru", "Текст")), false);

        NotificationService partial = new NotificationService(new ChannelFactory(List.of(new EmailChannel())));
        ok("незарегистрированный канал", partial.notify(req(SMS, "+79161234567", "Код")), false);
        try {
            new ChannelFactory(List.of(new EmailChannel(), new EmailChannel()));
            report("повторная регистрация канала", false, "нет исключения");
        } catch (IllegalArgumentException e) {
            report("повторная регистрация канала", true, e.getMessage());
        }
        System.out.println("\nИтог SelfCheck: пройдено " + passed + ", ошибок " + failed);
        if (failed > 0) System.exit(1);
    }

    private static NotificationRequest req(ChannelType t, String to, String text) { return new NotificationRequest(t, to, text); }
    private static void ok(String n, NotificationResult r, boolean expectedSuccess) { report(n, r.success() == expectedSuccess, r.toString()); }
    private static void report(String n, boolean ok, String info) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "[OK]   " : "[FAIL] ") + n + " -> " + info);
    }
}
