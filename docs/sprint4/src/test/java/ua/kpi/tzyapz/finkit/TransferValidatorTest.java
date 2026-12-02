package ua.kpi.tzyapz.finkit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Юніт-тести валідатора переказів: BL-40 (сума, баланс, денний ліміт 50 000 грн, однакові рахунки),
 * BL-50 і BL-60 (формат IBAN без мережевих перевірок).
 * Автори: Пузіков Костянтин (СМ) — BL-40, рядки 7–10 матриці; Керівник тестування (КТ) — рядки 11–13.
 * Спринт 4.
 */
@Tag("unit")
@DisplayName("TransferValidator — BL-40, BL-50, BL-60")
class TransferValidatorTest {

    /** Дійсні IBAN різних рахунків (UA + 27 цифр), щоб у тестах BL-40 не спрацьовували BL-50 і SAME_ACCOUNT. */
    private static final String FROM_IBAN = "UA213223130000026007233566001";
    private static final String TO_IBAN = "UA903052992990004149123456789";

    private TransferValidator validator;

    @BeforeEach
    void setUp() {
        validator = new TransferValidator();
    }

    // ---------- Автор: Пузіков Костянтин (СМ), спринт 4 ----------

    @ParameterizedTest(name = "BL-40: amount={0}, balance={1}, todaySpent={2} → порушень немає")
    @CsvSource({
            "1000.00, 5000.00, 0.00",
            "0.01, 5000.00, 0.00",
            "5000.00, 5000.00, 0.00",
            "9999.99, 100000.00, 40000.00",
            "10000.00, 100000.00, 40000.00"
    })
    @DisplayName("BL-40: звичайний переказ і межі amount > 0, amount ≤ balance, todaySpent + amount ≤ 50 000 — дозволено")
    void validateAllowsValidAndBoundaryTransfers(String amount, String balance, String todaySpent) {
        // arrange: звичайний переказ; amount = 0.01; amount = balance; todaySpent + amount = 49999.99 і 50000.00
        BigDecimal a = new BigDecimal(amount);
        BigDecimal b = new BigDecimal(balance);
        BigDecimal spent = new BigDecimal(todaySpent);

        // act
        List<TransferError> errors = validator.validate(FROM_IBAN, TO_IBAN, a, b, spent);

        // assert — набір із сумою 50000.00 на v1 червоний: MOD-04
        assertEquals(List.of(), errors, "переказ має бути дозволений");
    }

    @ParameterizedTest(name = "BL-40: amount={0} → AMOUNT_NOT_POSITIVE")
    @ValueSource(strings = {"0.00", "-0.01", "-100.00"})
    @DisplayName("BL-40: нульова або від'ємна сума — лише AMOUNT_NOT_POSITIVE")
    void validateRejectsNonPositiveAmount(String amount) {
        // arrange: баланс і ліміт заздалегідь достатні, IBAN дійсні й різні — інших порушень бути не може
        BigDecimal a = new BigDecimal(amount);

        // act
        List<TransferError> errors = validator.validate(
                FROM_IBAN, TO_IBAN, a, new BigDecimal("5000.00"), BigDecimal.ZERO);

        // assert
        assertEquals(List.of(TransferError.AMOUNT_NOT_POSITIVE), errors);
    }

    @Test
    @DisplayName("BL-40: amount = balance + 0.01 (5000.01 при балансі 5000.00) — INSUFFICIENT_FUNDS")
    void validateRejectsAmountAboveBalance() {
        // arrange
        BigDecimal amount = new BigDecimal("5000.01");
        BigDecimal balance = new BigDecimal("5000.00");

        // act
        List<TransferError> errors = validator.validate(FROM_IBAN, TO_IBAN, amount, balance, BigDecimal.ZERO);

        // assert
        assertEquals(List.of(TransferError.INSUFFICIENT_FUNDS), errors);
    }

    @ParameterizedTest(name = "BL-40: todaySpent={0} + amount={1} = 50000.01 → DAILY_LIMIT_EXCEEDED")
    @CsvSource({
            "40000.00, 10000.01",
            "0.00,     50000.01"
    })
    @DisplayName("BL-40: todaySpent + amount = 50 000.01 — DAILY_LIMIT_EXCEEDED")
    void validateRejectsDailyLimitExceeded(String todaySpent, String amount) {
        // arrange: баланс більший за суму, тож порушено лише денний ліміт
        BigDecimal balance = new BigDecimal("100000.00");

        // act
        List<TransferError> errors = validator.validate(
                FROM_IBAN, TO_IBAN, new BigDecimal(amount), balance, new BigDecimal(todaySpent));

        // assert
        assertEquals(List.of(TransferError.DAILY_LIMIT_EXCEEDED), errors);
    }
}
