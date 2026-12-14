package pr10;

import static pr10.DeliveryType.*;

/** Самопроверка всех четырёх политик и ошибок. */
public class SelfCheck {
    private static int passed, failed;
    private static final DeliveryService s = new DeliveryService(new DeliveryPolicyFactory());

    public static void main(String[] args) {
        cost("самовывоз 5 кг", PICKUP, 5, 0, 0.0);
        cost("самовывоз 30 кг (граница включается)", PICKUP, 30, 0, 0.0);
        notPossible("самовывоз 30.01 кг", PICKUP, 30.01, 0);
        cost("курьер 2 кг, 10 км: 300+250+30", STANDARD, 2, 10, 580.0);
        cost("курьер 20 кг, 50 км (обе границы включаются)", STANDARD, 20, 50, 1850.0);
        notPossible("курьер 50.5 км", STANDARD, 1, 50.5);
        cost("экспресс 1 кг, 1 км: минимум 900", EXPRESS, 1, 1, 900.0);
        cost("экспресс 1 кг, 20 км: (500+800)×1.5", EXPRESS, 1, 20, 1950.0);
        notPossible("экспресс 10.5 кг", EXPRESS, 10.5, 5);
        cost("ТК 100 кг, 700 км: 400+28000+500 (вариант 7)", TRANSPORT_COMPANY, 100, 700, 28900.0);
        cost("ТК 1000 кг, 10 км (нижняя граница расстояния)", TRANSPORT_COMPANY, 1000, 10, 5800.0);
        notPossible("ТК 9 км (ниже минимального расстояния)", TRANSPORT_COMPANY, 100, 9);
        notPossible("ТК 1000.1 кг", TRANSPORT_COMPANY, 1000.1, 100);
        error("вес 0", () -> new DeliveryRequest(PICKUP, 0, 1));
        error("отрицательное расстояние", () -> new DeliveryRequest(STANDARD, 1, -1));
        error("тип не задан", () -> new DeliveryRequest(null, 1, 1));
        text("неизвестный тип в CSV", Main.process(s, "drone;1;1"), "неизвестный способ доставки");
        text("пустой вес в CSV", Main.process(s, "standard;;1"), "должны быть числами");
        System.out.println("\nИтог SelfCheck: пройдено " + passed + ", ошибок " + failed);
        if (failed > 0) System.exit(1);
    }

    private static void cost(String n, DeliveryType t, double w, double d, double expected) {
        double actual = s.calculate(new DeliveryRequest(t, w, d));
        report(n, actual == expected, actual + " руб.");
    }
    private static void notPossible(String n, DeliveryType t, double w, double d) {
        try { s.calculate(new DeliveryRequest(t, w, d)); report(n, false, "расчёт выполнен"); }
        catch (DeliveryNotPossibleException e) { report(n, true, e.getMessage()); }
    }
    private static void error(String n, Runnable r) {
        try { r.run(); report(n, false, "нет исключения"); } catch (IllegalArgumentException e) { report(n, true, e.getMessage()); }
    }
    private static void text(String n, String actual, String part) { report(n, actual.contains(part), actual); }
    private static void report(String n, boolean ok, String info) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "[OK]   " : "[FAIL] ") + n + " -> " + info);
    }
}
