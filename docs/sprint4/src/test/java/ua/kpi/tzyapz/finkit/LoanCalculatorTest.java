package ua.kpi.tzyapz.finkit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Юніт-тести кредитного калькулятора: BL-10 (щомісячний платіж), BL-20 (переплата),
 * BL-30 (межі параметрів), BL-80 (null-аргументи). Очікувані значення обчислені за формулою SRS 1.1.
 * Автори: Лук'яненко Арсеній (ТА); Майоров Антон (АО) — межі поза діапазоном, null, контрольний приклад BL-20;
 * Пузіков Костянтин (СМ) — віднімання P у BL-20. Спринт 4.
 */
@Tag("unit")
@DisplayName("LoanCalculator — BL-10, BL-20, BL-30, BL-80")
class LoanCalculatorTest {

    private LoanCalculator calc;

    @BeforeEach
    void setUp() {
        calc = new LoanCalculator();
    }

    // На v1 червоний (2 набори): MOD-02
    @ParameterizedTest(name = "BL-10: P={0}, r={1}, n={2} → A={3}")
    @CsvSource({
            "100000.00, 12, 12, 8884.88",
            "100000.00, 10, 12, 8791.59",
            "50000.00, 7, 24, 2238.63"
    })
    @DisplayName("BL-10: ануїтетний платіж рахується без проміжного округлення, HALF_UP до копійок")
    void monthlyPaymentCalculatesAndRoundsHalfUp(String principal, String rate, int months, String expected) {
        BigDecimal actual = calc.monthlyPayment(new BigDecimal(principal), new BigDecimal(rate), months);

        assertAll(
                () -> assertEquals(new BigDecimal(expected), actual,
                        "платіж має дорівнювати значенню з формули SRS"),
                () -> assertEquals(2, actual.scale(), "результат має рівно два знаки після коми")
        );
    }

    @ParameterizedTest(name = "BL-20: P={0}, r={1}, n={2} → переплата {3}")
    @CsvSource({
            "100000.00, 12, 12, 6618.56",
            "200000.00, 24, 12, 26943.04",
            "500000.00, 36, 6, 53792.50"
    })
    @DisplayName("BL-20: переплата = A·n − P, де A — уже округлений платіж BL-10")
    void totalInterestUsesRoundedMonthlyPayment(String principal, String rate, int months, String expected) {
        BigDecimal actual = calc.totalInterest(new BigDecimal(principal), new BigDecimal(rate), months);

        assertEquals(new BigDecimal(expected), actual);
    }

    // На v1 червоний (3 набори з n = 3): MOD-01
    @ParameterizedTest(name = "BL-30: межа приймається — P={0}, r={1}, n={2}")
    @CsvSource({
            "1000.00, 5, 3",
            "1000.01, 5, 3",
            "999999.99, 40, 60",
            "1000000.00, 40, 60",
            "100000.00, 5, 60",
            "100000.00, 40, 3"
    })
    @DisplayName("BL-30: нижня і верхня межі P, n, r включно — жодного винятку")
    void loanMethodsAcceptInclusiveBoundaries(String principal, String rate, int months) {
        BigDecimal p = new BigDecimal(principal);
        BigDecimal r = new BigDecimal(rate);

        assertAll(
                () -> assertDoesNotThrow(() -> calc.monthlyPayment(p, r, months),
                        "межа діапазону не має кидати виняток"),
                () -> assertDoesNotThrow(() -> calc.totalInterest(p, r, months),
                        "межа діапазону не має кидати виняток")
        );
    }

    // ---------- Автор: Майоров Антон (АО), спринт 4 ----------

    @ParameterizedTest(name = "BL-30: monthlyPayment, поза межею — P={0}, r={1}, n={2}")
    @CsvSource({
            "999.99, 12, 12",
            "1000000.01, 12, 12",
            "100000.00, 12, 2",
            "100000.00, 12, 61",
            "100000.00, 4.99, 12",
            "100000.00, 40.01, 12"
    })
    @DisplayName("BL-30: monthlyPayment — значення одразу за межею P, n, r дає IllegalArgumentException")
    void monthlyPaymentOutOfBoundsThrows(String principal, String rate, int months) {
        // arrange: у кожному рядку за межею лише один параметр, решта — типові допустимі
        BigDecimal p = new BigDecimal(principal);
        BigDecimal r = new BigDecimal(rate);

        // act + assert
        assertThrows(IllegalArgumentException.class, () -> calc.monthlyPayment(p, r, months));
    }

    @ParameterizedTest(name = "BL-30: totalInterest, поза межею — P={0}, r={1}, n={2}")
    @CsvSource({
            "999.99, 12, 12",
            "1000000.01, 12, 12",
            "100000.00, 12, 2",
            "100000.00, 12, 61",
            "100000.00, 4.99, 12",
            "100000.00, 40.01, 12"
    })
    @DisplayName("BL-30: totalInterest — значення одразу за межею P, n, r дає IllegalArgumentException")
    void totalInterestOutOfBoundsThrows(String principal, String rate, int months) {
        BigDecimal p = new BigDecimal(principal);
        BigDecimal r = new BigDecimal(rate);

        assertThrows(IllegalArgumentException.class, () -> calc.totalInterest(p, r, months));
    }

    @Test
    @DisplayName("BL-80: null замість суми або ставки — IllegalArgumentException в обох методах")
    void loanMethodsRejectNullArguments() {
        // arrange
        BigDecimal p = new BigDecimal("100000.00");
        BigDecimal r = new BigDecimal("12");

        // act + assert: чотири незалежні виклики, звіт покаже всі розбіжності
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> calc.monthlyPayment(null, r, 12), "monthlyPayment: principal = null"),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> calc.monthlyPayment(p, null, 12), "monthlyPayment: annualRatePercent = null"),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> calc.totalInterest(null, r, 12), "totalInterest: principal = null"),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> calc.totalInterest(p, null, 12), "totalInterest: annualRatePercent = null")
        );
    }

    @Test
    @DisplayName("BL-20: контрольний приклад плану тестування — P=100000, r=20, n=12 → переплата 11161.40")
    void totalInterestMatchesTestPlanControlExample() {
        // arrange: за BL-10 A = 9263.45 (i = 20/12/100 без проміжного округлення);
        // переплата = 9263.45 · 12 − 100000.00 = 11161.40
        BigDecimal expected = new BigDecimal("11161.40");

        // act
        BigDecimal actual = calc.totalInterest(new BigDecimal("100000.00"), new BigDecimal("20"), 12);

        // assert — на v1 червоний: MOD-02
        assertEquals(expected, actual);
    }

    // ---------- Автор: Пузіков Костянтин (СМ), спринт 4 ----------

    @Test
    @DisplayName("BL-20: P=1000, r=5, n=3 → переплата 8.33 — від A·n віднімається саме P")
    void totalInterestSubtractsPrincipalExactly() {
        // arrange: P без копійок (шкала 0) — віднімається саме P, а не сума з іншою шкалою.
        // За BL-10 A = 336.11 (i = 5/12/100 без проміжного округлення); переплата = 336.11 · 3 − 1000 = 8.33
        BigDecimal principal = new BigDecimal("1000");
        BigDecimal expected = new BigDecimal("8.33");

        // act: assertDoesNotThrow — щоб виняток на межі n = 3 (MOD-01) був падінням, а не Error
        BigDecimal actual = assertDoesNotThrow(
                () -> calc.totalInterest(principal, new BigDecimal("5"), 3),
                "n = 3 — допустима межа BL-30");

        // assert — на v1 червоний: MOD-01 (n = 3), після його виправлення — MOD-02 (r = 5 не кратна 12)
        assertEquals(expected, actual);
    }
}
