package pr14;

/**
 * Расчёт премии сотрудника.
 * Автор: Бараев Роман Олегович, группа ЭФБО-04-25.
 *
 * Правила:
 *  - KPI < 40 %          -> премии нет (вариант 7: граница KPI 40);
 *  - 40 % <= KPI < 80 %  -> базовая ставка 10 % оклада;
 *  - KPI >= 80 %         -> повышенная ставка 20 % оклада (79.99 и 80.00 — разные правила);
 *  - множитель рейтинга: 1–2 -> 0.5, 3 -> 1.0, 4–5 -> 1.2;
 *  - стаж от 5 лет включительно добавляет 5 % оклада (только если премия положена);
 *  - отрицательные оклад, KPI, стаж и рейтинг вне 1..5 отклоняются.
 */
public class BonusCalculator {
    /** Вариант 7: нижняя граница KPI, ниже которой премия не начисляется. */
    static final double KPI_MIN_PERCENT = 40.0;
    static final double KPI_HIGH_PERCENT = 80.0;
    static final double KPI_MAX_PERCENT = 200.0;
    static final double BASE_RATE = 0.10;
    static final double HIGH_RATE = 0.20;
    static final int SENIORITY_YEARS = 5;
    static final double SENIORITY_RATE = 0.05;

    public double calculate(EmployeePerformance p) {
        validate(p);
        double rate = kpiRate(p.getKpiPercent());
        if (rate == 0.0) {
            return 0.0;
        }
        double bonus = p.getSalary() * rate * ratingMultiplier(p.getRating());
        if (p.getYears() >= SENIORITY_YEARS) {                 // дефект 3: было years > 5
            bonus += p.getSalary() * SENIORITY_RATE;
        }
        return Math.round(bonus * 100.0) / 100.0;
    }

    double kpiRate(double kpi) {
        if (kpi >= KPI_HIGH_PERCENT) {                          // дефект 1: было kpi > 80
            return HIGH_RATE;
        }
        if (kpi >= KPI_MIN_PERCENT) {
            return BASE_RATE;
        }
        return 0.0;
    }

    double ratingMultiplier(int rating) {
        if (rating >= 4) return 1.2;
        if (rating == 3) return 1.0;
        return 0.5;                                             // дефект 4: рейтинг 1–2 давал 1.0
    }

    private void validate(EmployeePerformance p) {
        if (p == null) {
            throw new IllegalArgumentException("показатели сотрудника не заданы");
        }
        if (p.getSalary() < 0 || Double.isNaN(p.getSalary())) {   // дефект 2: отрицательный оклад принимался
            throw new IllegalArgumentException("оклад не может быть отрицательным: " + p.getSalary());
        }
        if (p.getKpiPercent() < 0 || p.getKpiPercent() > KPI_MAX_PERCENT || Double.isNaN(p.getKpiPercent())) {
            throw new IllegalArgumentException("KPI должен быть в диапазоне 0..200 %: " + p.getKpiPercent());
        }
        if (p.getRating() < 1 || p.getRating() > 5) {
            throw new IllegalArgumentException("рейтинг должен быть от 1 до 5: " + p.getRating());
        }
        if (p.getYears() < 0) {
            throw new IllegalArgumentException("стаж не может быть отрицательным: " + p.getYears());
        }
    }
}
