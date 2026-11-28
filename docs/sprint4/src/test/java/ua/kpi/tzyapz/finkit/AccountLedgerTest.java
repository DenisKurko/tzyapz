package ua.kpi.tzyapz.finkit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Юніт-тести книги обліку рахунку: BL-70 (внесення, зняття, овердрафт), BL-75 (склад і порядок історії),
 * BL-80 (реакція на null).
 * Автори: Лук'яненко Арсеній (ТА) — BL-75, BL-80; Майоров Антон (АО) — BL-70. Спринт 4.
 */
@Tag("unit")
@DisplayName("AccountLedger — BL-70, BL-75, BL-80")
class AccountLedgerTest {

    private AccountLedger ledger;

    @BeforeEach
    void setUp() {
        ledger = new AccountLedger();
    }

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
}
