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
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Юніт-тести книги обліку рахунку: BL-70 (внесення, зняття, овердрафт), BL-75 (склад і порядок історії),
 * BL-80 (реакція на null).
 * Автори: Лук'яненко Арсеній (ТА) — BL-75, BL-80; Прудиус Олександр (ІТ) — BL-70;
 * Майоров Антон (АО) — BL-70. Спринт 4.
 */
@Tag("unit")
@DisplayName("AccountLedger — BL-70, BL-75, BL-80")
class AccountLedgerTest {

    private AccountLedger ledger;

    @BeforeEach
    void setUp() {
        ledger = new AccountLedger();
    }

    // На v1 червоний: MOD-03
    @Test
    @DisplayName("BL-75: історія від найстарішої операції, відхилені операції не записуються")
    void historyPreservesOldestFirstOrderAndExcludesRejected() {
        // arrange: дві успішні операції і одна відхилена між ними
        ledger.deposit(new BigDecimal("100.00"));
        ledger.withdraw(new BigDecimal("40.25"));

        // act
        assertThrows(IllegalStateException.class,
                () -> ledger.withdraw(new BigDecimal("100.00")),
                "зняття понад баланс має кидати виняток");
        List<LedgerEntry> history = ledger.history();

        // assert
        LedgerEntry first = history.get(0);
        LedgerEntry second = history.get(1);

        assertAll(
                () -> assertEquals(2, history.size(), "відхилена операція не потрапляє в історію"),
                () -> assertEquals(LedgerEntry.Type.DEPOSIT, first.type(), "першим іде найстаріший запис"),
                () -> assertEquals(new BigDecimal("100.00"), first.amount()),
                () -> assertEquals(new BigDecimal("100.00"), first.balanceAfter()),
                () -> assertEquals(LedgerEntry.Type.WITHDRAWAL, second.type()),
                () -> assertEquals(new BigDecimal("40.25"), second.amount()),
                () -> assertEquals(new BigDecimal("59.75"), second.balanceAfter()),
                () -> assertEquals(new BigDecimal("59.75"), ledger.balance()),
                () -> assertThrows(UnsupportedOperationException.class, () -> history.add(first),
                        "історія має бути незмінюваною")
        );
    }

    @Test
    @DisplayName("BL-80: null у deposit і withdraw — IllegalArgumentException, баланс та історія незмінні")
    void nullAmountsThrowIllegalArgumentAndKeepState() {
        ledger.deposit(new BigDecimal("50.00"));

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> ledger.deposit(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> ledger.withdraw(null)),
                () -> assertEquals(new BigDecimal("50.00"), ledger.balance()),
                () -> assertEquals(1, ledger.history().size())
        );
    }

    // ---------- Автор: Прудиус Олександр (ІТ), спринт 4 (перенесено з гілки IT-sprint4) ----------

    @Test
    @DisplayName("BL-70: новостворений рахунок має баланс 0.00 (scale 2) та порожню історію")
    void newLedgerHasZeroBalanceAndEmptyHistory() {
        AccountLedger ledger = new AccountLedger();

        assertEquals(new BigDecimal("0.00"), ledger.balance());
        assertEquals(2, ledger.balance().scale());
        assertTrue(ledger.history().isEmpty());
    }

    @ParameterizedTest(name = "BL-70: внесення {0} збільшує баланс зі шкалою 2 за HALF_UP")
    @CsvSource({
        "0.01, 0.01",
        "100.50, 100.50",
        "10.005, 10.01"
    })
    @DisplayName("BL-70: внесення збільшує баланс, округлення HALF_UP до копійок")
    void depositIncreasesBalanceAndRoundsHalfUp(String in, String out) {
        AccountLedger ledger = new AccountLedger();

        ledger.deposit(new BigDecimal(in));
        assertEquals(new BigDecimal(out), ledger.balance());
        assertEquals(2, ledger.balance().scale());
    }

    // На v1 червоний: MOD-04
    @Test
    @DisplayName("BL-70: часткове зняття 100.00 → 59.75 та зняття рівно до нуля 59.75 → 0.00")
    void withdrawWithinAndAtExactBalanceSucceeds() {
        AccountLedger ledger = new AccountLedger();
        ledger.deposit(new BigDecimal("100.00"));

        ledger.withdraw(new BigDecimal("40.25"));
        assertEquals(new BigDecimal("59.75"), ledger.balance());

        assertDoesNotThrow(() -> ledger.withdraw(new BigDecimal("59.75")),
                "зняття суми, що дорівнює балансу, дозволене (amount ≤ balance)");
        assertEquals(new BigDecimal("0.00"), ledger.balance());
    }

    // ---------- Автор: Майоров Антон (АО), спринт 4 ----------

    @Test
    @DisplayName("BL-70: зняття понад баланс (баланс + 0.01) — IllegalStateException, баланс та історія незмінні")
    void withdrawAboveBalanceThrowsIllegalStateAndKeepsState() {
        // arrange
        ledger.deposit(new BigDecimal("100.00"));
        List<LedgerEntry> historyBefore = ledger.history();

        // act
        assertThrows(IllegalStateException.class, () -> ledger.withdraw(new BigDecimal("100.01")));

        // assert
        assertAll(
                () -> assertEquals(new BigDecimal("100.00"), ledger.balance(), "баланс не змінився"),
                () -> assertEquals(historyBefore, ledger.history(), "історія не змінилась")
        );
    }

    @ParameterizedTest(name = "BL-70: сума {0} — IllegalArgumentException, стан незмінний")
    @ValueSource(strings = {"0", "0.00", "-0.01", "-100.00"})
    @DisplayName("BL-70: нульова або від'ємна сума в deposit і withdraw — IllegalArgumentException, стан незмінний")
    void nonPositiveAmountsThrowIllegalArgumentAndKeepState(String amount) {
        // arrange
        ledger.deposit(new BigDecimal("50.00"));
        List<LedgerEntry> historyBefore = ledger.history();
        BigDecimal value = new BigDecimal(amount);

        // act + assert
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> ledger.deposit(value), "deposit"),
                () -> assertThrows(IllegalArgumentException.class, () -> ledger.withdraw(value), "withdraw"),
                () -> assertEquals(new BigDecimal("50.00"), ledger.balance(), "баланс не змінився"),
                () -> assertEquals(historyBefore, ledger.history(), "історія не змінилась")
        );
    }

    @Test
    @DisplayName("BL-70: послідовність внесення і двох знять — баланс 199.50, balanceAfter кожного запису узгоджений")
    void depositAndWithdrawSequenceKeepsBalanceConsistent() {
        // arrange
        ledger.deposit(new BigDecimal("500.00"));
        ledger.withdraw(new BigDecimal("200.00"));

        // act
        ledger.withdraw(new BigDecimal("100.50"));

        // assert: порядок історії перевіряє рядок 19 (BL-75), тут — лише значення
        Set<BigDecimal> balancesAfter = ledger.history().stream()
                .map(LedgerEntry::balanceAfter)
                .collect(Collectors.toSet());
        assertAll(
                () -> assertEquals(new BigDecimal("199.50"), ledger.balance()),
                () -> assertEquals(3, ledger.history().size()),
                () -> assertEquals(Set.of(new BigDecimal("500.00"), new BigDecimal("300.00"),
                        new BigDecimal("199.50")), balancesAfter)
        );
    }
}
