package ua.kpi.tzyapz.finkit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Юніт-тести для книги обліку рахунку (AccountLedger) (вимоги BL-70, BL-80).
 */
@DisplayName("ФінКит — тести книги обліку рахунку")
class AccountLedgerTest {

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
    void depositIncreasesBalanceAndRoundsHalfUp(String in, String out) {
        AccountLedger ledger = new AccountLedger();

        ledger.deposit(new BigDecimal(in));
        assertEquals(new BigDecimal(out), ledger.balance());
        assertEquals(2, ledger.balance().scale());
    }

    @Test
    @DisplayName("BL-70: часткове зняття 100.00 → 59.75 та зняття рівно до нуля 59.75 → 0.00")
    void withdrawWithinAndAtExactBalanceSucceeds() {
        AccountLedger ledger = new AccountLedger();
        ledger.deposit(new BigDecimal("100.00"));

        ledger.withdraw(new BigDecimal("40.25"));
        assertEquals(new BigDecimal("59.75"), ledger.balance());

        ledger.withdraw(new BigDecimal("59.75"));
        assertEquals(new BigDecimal("0.00"), ledger.balance());
    }
}
