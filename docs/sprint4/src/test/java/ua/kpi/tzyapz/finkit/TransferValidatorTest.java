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
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Юніт-тести валідатора переказів: BL-40 (сума, баланс, денний ліміт 50 000 грн, однакові рахунки),
 * BL-50 і BL-60 (формат IBAN без мережевих перевірок).
 * Автори: Пузіков Костянтин (СМ) — BL-40, рядки 7–10 матриці;
 * Майоров Антон (АО) — BL-40, BL-50, BL-60, рядки 11–13 (перша версія рядків 7–10 — теж АО, 01.12.2026).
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

        // assert — набір із сумою 50000.00 на v1 червоний: MOD-05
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

    // ---------- Автор: Майоров Антон (АО), спринт 4 ----------

    @Test
    @DisplayName("BL-40: однакові IBAN — SAME_ACCOUNT; кілька порушень — усі коди в переліку")
    void validateRejectsSameAccountAndCollectsMultipleErrors() {
        // act: лише однакові рахунки; і однакові рахунки + сума понад баланс + понад ліміт
        List<TransferError> sameOnly = validator.validate(FROM_IBAN, FROM_IBAN,
                new BigDecimal("100.00"), new BigDecimal("5000.00"), BigDecimal.ZERO);
        List<TransferError> several = validator.validate(FROM_IBAN, FROM_IBAN,
                new BigDecimal("60000.00"), new BigDecimal("1000.00"), BigDecimal.ZERO);

        // assert: порядок кодів BL-40 не задає, тому порівнюємо множини
        assertAll(
                () -> assertEquals(List.of(TransferError.SAME_ACCOUNT), sameOnly),
                () -> assertEquals(3, several.size(), "кожне порушення — один раз: " + several),
                () -> assertEquals(Set.of(TransferError.SAME_ACCOUNT, TransferError.INSUFFICIENT_FUNDS,
                        TransferError.DAILY_LIMIT_EXCEEDED), Set.copyOf(several))
        );
    }

    @ParameterizedTest(name = "BL-50: isValidIban(\"{0}\") = {1}")
    @CsvSource(value = {
            "UA213223130000026007233566001, true",    // UA + 27 цифр
            "UA21322313000002600723356600, false",    // 26 цифр
            "UA2132231300000260072335660012, false",  // 28 цифр
            "ua213223130000026007233566001, false",   // літери малими (питання замовнику: BL-50)
            "PL213223130000026007233566001, false",   // інша країна
            "UA21322313000002600723356600A, false",   // літера серед цифр
            "UA21 3223 1300 0002 6007 2335 6600 1, false", // з пробілами (питання замовнику: BL-50)
            "'', false",                              // порожній рядок
            "NULL, false"                             // null
    }, nullValues = "NULL")
    @DisplayName("BL-50: формат IBAN — «UA» і рівно 27 цифр")
    void isValidIbanChecksUaFormatBoundaries(String iban, boolean expected) {
        assertEquals(expected, TransferValidator.isValidIban(iban));
    }

    @Test
    @DisplayName("BL-50, BL-60: формат перевіряється для обох IBAN і лише формат")
    void validateChecksBothIbansFormatOffline() {
        // arrange: усі інші умови BL-40 виконані
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal balance = new BigDecimal("5000.00");

        // act
        List<TransferError> badFrom = validator.validate("UA123", TO_IBAN, amount, balance, BigDecimal.ZERO);
        List<TransferError> badTo = validator.validate(FROM_IBAN, "UA123", amount, balance, BigDecimal.ZERO);
        // BL-60: формально правильні, але вигадані рахунки — реєстр не перевіряється
        List<TransferError> madeUp = validator.validate(
                "UA000000000000000000000000000", "UA999999999999999999999999999",
                amount, balance, BigDecimal.ZERO);

        // assert — badTo на v1 червоний: MOD-06
        assertAll(
                () -> assertEquals(List.of(TransferError.INVALID_FROM_IBAN), badFrom),
                () -> assertEquals(List.of(TransferError.INVALID_TO_IBAN), badTo),
                () -> assertTrue(madeUp.isEmpty(), "BL-60: лише формат, отримали " + madeUp)
        );
    }
}
