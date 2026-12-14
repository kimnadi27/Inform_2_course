package pr10;

/** Округление денежных сумм до копеек. */
final class Money {
    private Money() { }
    static double round(double v) { return Math.round(v * 100.0) / 100.0; }
}
