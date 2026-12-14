package pr14;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Исполняемая спецификация BonusCalculator. Каждый тест создаёт свои данные и не зависит от порядка. */
class BonusCalculatorTest {
    private static final double SALARY = 100_000;
    private static final double EPS = 0.001;
    private BonusCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new BonusCalculator();
    }

    private double bonus(double salary, double kpi, int rating, int years) {
        return calculator.calculate(new EmployeePerformance(salary, kpi, rating, years));
    }

    @Test
    @DisplayName("Типовой случай: KPI 85 %, рейтинг 3, стаж 2 -> 20 % оклада")
    void typicalHighKpi() {
        assertEquals(20_000, bonus(SALARY, 85, 3, 2), EPS);
    }

    @Test
    @DisplayName("Граница: KPI 79.99 % -> базовая ставка 10 %")
    void kpiJustBelowHighBoundary() {
        assertEquals(10_000, bonus(SALARY, 79.99, 3, 0), EPS);
    }

    @Test
    @DisplayName("Граница (дефект 1): KPI ровно 80.00 % -> повышенная ставка 20 %")
    void kpiExactlyAtHighBoundary() {
        assertEquals(20_000, bonus(SALARY, 80.00, 3, 0), EPS);
    }

    @Test
    @DisplayName("Граница варианта 7: KPI 39.99 % -> премии нет")
    void kpiJustBelowMinimum() {
        assertEquals(0, bonus(SALARY, 39.99, 5, 10), EPS);
    }

    @Test
    @DisplayName("Граница варианта 7: KPI ровно 40.00 % -> базовая ставка")
    void kpiExactlyAtMinimum() {
        assertEquals(10_000, bonus(SALARY, 40.00, 3, 0), EPS);
    }

    @Test
    @DisplayName("Граница (дефект 3): стаж ровно 5 лет даёт надбавку 5 %")
    void seniorityExactlyFiveYears() {
        assertEquals(15_000, bonus(SALARY, 50, 3, 5), EPS);
    }

    @Test
    @DisplayName("Граница: стаж 4 года надбавки не даёт")
    void seniorityFourYears() {
        assertEquals(10_000, bonus(SALARY, 50, 3, 4), EPS);
    }

    @Test
    @DisplayName("Дефект 4: рейтинг 2 уменьшает премию вдвое")
    void lowRatingHalvesBonus() {
        assertEquals(5_000, bonus(SALARY, 50, 2, 0), EPS);
    }

    @Test
    @DisplayName("Нулевой оклад допустим и даёт нулевую премию")
    void zeroSalary() {
        assertEquals(0, bonus(0, 90, 5, 10), EPS);
    }

    @Test
    @DisplayName("Дефект 2: отрицательный оклад отклоняется")
    void negativeSalaryRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(-1, 90, 3, 1));
    }

    @Test
    @DisplayName("Отрицательный KPI отклоняется")
    void negativeKpiRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(SALARY, -0.01, 3, 1));
    }

    @Test
    @DisplayName("Отрицательный стаж отклоняется")
    void negativeYearsRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(SALARY, 50, 3, -1));
    }

    @Test
    @DisplayName("Отсутствующие показатели отклоняются")
    void nullPerformanceRejected() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(null));
    }

    @ParameterizedTest(name = "рейтинг {0} вне 1..5 отклоняется")
    @CsvSource({"0", "6", "-1"})
    void ratingOutOfRangeRejected(int rating) {
        assertThrows(IllegalArgumentException.class, () -> bonus(SALARY, 50, rating, 1));
    }

    @ParameterizedTest(name = "KPI {0} %, рейтинг {1}, стаж {2} -> {3}")
    @CsvSource({
            "0,      3, 0,  0",
            "39.99,  4, 6,  0",
            "40,     1, 0,  5000",
            "60,     4, 0,  12000",
            "79.99,  5, 5,  17000",
            "80,     4, 5,  29000",
            "150,    3, 10, 25000",
            "200,    5, 0,  24000"
    })
    void bonusTable(double kpi, int rating, int years, double expected) {
        assertEquals(expected, bonus(SALARY, kpi, rating, years), EPS);
    }
}
