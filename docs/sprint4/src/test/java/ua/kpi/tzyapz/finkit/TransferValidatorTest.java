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
 * Юніт-тести валідатора переказів: BL-40 (правила переказу), BL-50 (формат IBAN),
 * BL-60 (перевіряється лише формат). Очікувані значення — з SRS 1.1.
 * Автор: Майоров Антон (АО), спринт 4.
 */
@Tag("unit")
@DisplayName("TransferValidator — BL-40, BL-50, BL-60")
class TransferValidatorTest {

    /** Два різні IBAN правильного формату: «UA» + 27 цифр. */
    private static final String FROM = "UA213223130000026007233566001";
    private static final String TO = "UA903052992990004149123456789";

    private TransferValidator validator;

    @BeforeEach
    void setUp() {
        validator = new TransferValidator();
    }

    @ParameterizedTest(name = "BL-40: дозволено — amount={0}, balance={1}, todaySpent={2}")
    @CsvSource({
            "1000.00, 5000.00, 0.00",          // типовий переказ
            "0.01, 5000.00, 0.00",             // найменша додатна сума
            "5000.00, 5000.00, 0.00",          // amount = balance
            "9999.99, 60000.00, 40000.00",     // todaySpent + amount = 49 999.99
            "10000.00, 60000.00, 40000.00"     // todaySpent + amount = 50 000.00 — межа включно (MOD-05)
    })
    @DisplayName("BL-40: допустимі значення і межі включно — перелік порушень порожній")
    void validateAllowsValidAndBoundaryTransfers(String amount, String balance, String todaySpent) {
        // act
        List<TransferError> errors = validator.validate(FROM, TO,
                new BigDecimal(amount), new BigDecimal(balance), new BigDecimal(todaySpent));

        // assert
        assertTrue(errors.isEmpty(), "очікували порожній перелік, отримали " + errors);
    }

    @ParameterizedTest(name = "BL-40: сума {0} — AMOUNT_NOT_POSITIVE")
    @ValueSource(strings = {"0.00", "-0.01", "-100.00"})
    @DisplayName("BL-40: нульова або від'ємна сума — AMOUNT_NOT_POSITIVE")
    void validateRejectsNonPositiveAmount(String amount) {
        List<TransferError> errors = validator.validate(FROM, TO,
                new BigDecimal(amount), new BigDecimal("5000.00"), BigDecimal.ZERO);

        assertEquals(List.of(TransferError.AMOUNT_NOT_POSITIVE), errors);
    }

    @Test
    @DisplayName("BL-40: сума на 0.01 більша за баланс — INSUFFICIENT_FUNDS")
    void validateRejectsAmountAboveBalance() {
        // arrange: баланс 5000.00, сума = баланс + 0.01
        BigDecimal balance = new BigDecimal("5000.00");
        BigDecimal amount = new BigDecimal("5000.01");

        // act
        List<TransferError> errors = validator.validate(FROM, TO, amount, balance, BigDecimal.ZERO);

        // assert
        assertEquals(List.of(TransferError.INSUFFICIENT_FUNDS), errors);
    }

    @ParameterizedTest(name = "BL-40: todaySpent={1} + amount={0} = 50 000.01 — DAILY_LIMIT_EXCEEDED")
    @CsvSource({
            "10000.01, 40000.00",
            "50000.01, 0.00"
    })
    @DisplayName("BL-40: денний ліміт перевищено на 0.01 — DAILY_LIMIT_EXCEEDED")
    void validateRejectsDailyLimitExceeded(String amount, String todaySpent) {
        List<TransferError> errors = validator.validate(FROM, TO,
                new BigDecimal(amount), new BigDecimal("100000.00"), new BigDecimal(todaySpent));

        assertEquals(List.of(TransferError.DAILY_LIMIT_EXCEEDED), errors);
    }

    @Test
    @DisplayName("BL-40: однакові IBAN — SAME_ACCOUNT; кілька порушень — усі коди в переліку")
    void validateRejectsSameAccountAndCollectsMultipleErrors() {
        // act: лише однакові рахунки; і однакові рахунки + сума понад баланс + понад ліміт
        List<TransferError> sameOnly = validator.validate(FROM, FROM,
                new BigDecimal("100.00"), new BigDecimal("5000.00"), BigDecimal.ZERO);
        List<TransferError> several = validator.validate(FROM, FROM,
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
        List<TransferError> badFrom = validator.validate("UA123", TO, amount, balance, BigDecimal.ZERO);
        List<TransferError> badTo = validator.validate(FROM, "UA123", amount, balance, BigDecimal.ZERO);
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
