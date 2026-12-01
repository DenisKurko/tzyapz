# Матриця покриття BL-вимог · Спринт 4 · «ФінКит»

- **Продукт:** П2 «ФінКит» · **Модуль:** `ua.kpi.tzyapz.finkit` v1.0.0
- **Еталон:** SRS 1.1, розділ 5, вимоги `BL-10` … `BL-80`
- **Автор матриці:** Лук'яненко Арсеній (ТА) · **Оновлено:** 01.12.2026

## Розподіл тестів за ролями

| Роль | Тестів | Тест-класи | Рецензент |
|---|---:|---|---|
| Тест-аналітик (ТА) | 5 | `LoanCalculatorTest`, `AccountLedgerTest` | СМ |
| Аудитор-опонент (АО) | 15 | `LoanCalculatorTest`, `AccountLedgerTest`, `TransferValidatorTest` | СМ |
| Скрам-майстер / рецензент (СМ) | 0 | — (рядки 7–10, 22 виконав АО) | — |
| Керівник тестування (КТ) | 0 | — (рядки 11–13 виконав АО) | — |
| Інженер з тестування (ІТ) | 3 | `AccountLedgerTest` (рядок 21 виконав АО, рядок 24 вилучено) | СМ |
| **Разом** | **23** | норматив ≥20 для п'яти осіб | |

## Матриця BL-вимога → правило → тест → рецензент

| № | BL | Тест-клас | Тест-метод | Тип | Правило, дані та межі | Автор | Рецензент | Статус |
|:--:|---|---|---|---|---|:--:|:--:|---|
| 1 | `BL-10` | `LoanCalculatorTest` | `monthlyPaymentCalculatesAndRoundsHalfUp` | @ParameterizedTest, @CsvSource | 100000; 12; 12 → 8884.88 · 100000; 10; 12 → 8791.59 · 50000; 7; 24 → 2238.63; HALF_UP, scale 2 | ТА | СМ | Прогін 01.12: **червоний → MOD-02** |
| 2 | `BL-20` | `LoanCalculatorTest` | `totalInterestUsesRoundedMonthlyPayment` | @ParameterizedTest, @CsvSource | A·n − P від округленого A: 100000; 12; 12 → 6618.56 · 200000; 24; 12 → 26943.04 · 500000; 36; 6 → 53792.50 | ТА | СМ | Прогін 01.12: зелений |
| 3 | `BL-30` | `LoanCalculatorTest` | `loanMethodsAcceptInclusiveBoundaries` | @ParameterizedTest, @CsvSource | Межі включно: P 1000.00 / 1000.01 / 999999.99 / 1000000.00 · n 3 / 60 · r 5 / 40 | ТА | СМ | Прогін 01.12: **червоний → MOD-01** |
| 4 | `BL-30` | `LoanCalculatorTest` | `monthlyPaymentOutOfBoundsThrows` | @ParameterizedTest, @CsvSource | Поза межами → IllegalArgumentException: P 999.99 і 1000000.01 · n 2 і 61 · r 4.99 і 40.01 | АО | СМ | Прогін 01.12: зелений |
| 5 | `BL-30` | `LoanCalculatorTest` | `totalInterestOutOfBoundsThrows` | @ParameterizedTest, @CsvSource | Те саме для totalInterest: P 999.99 / 1000000.01 · n 2 / 61 · r 4.99 / 40.01 | АО | СМ | Прогін 01.12: зелений |
| 6 | `BL-80` | `LoanCalculatorTest` | `loanMethodsRejectNullArguments` | @Test, assertAll | null для principal і annualRatePercent в обох методах → IllegalArgumentException | АО | СМ | Прогін 01.12: зелений |
| 7 | `BL-40` | `TransferValidatorTest` | `validateAllowsValidAndBoundaryTransfers` | @ParameterizedTest, @CsvSource | Дозволено: звичайний переказ, amount 0.01, amount == balance, todaySpent + amount = 49999.99 і 50000.00 → порожній список | АО | КТ | Прогін 01.12: **червоний → MOD-05** |
| 8 | `BL-40` | `TransferValidatorTest` | `validateRejectsNonPositiveAmount` | @ParameterizedTest, @ValueSource | 0.00, -0.01, -100.00 → AMOUNT_NOT_POSITIVE | АО | КТ | Прогін 01.12: зелений |
| 9 | `BL-40` | `TransferValidatorTest` | `validateRejectsAmountAboveBalance` | @Test | amount = balance + 0.01 (5000.01 при 5000.00) → INSUFFICIENT_FUNDS | АО | КТ | Прогін 01.12: зелений |
| 10 | `BL-40` | `TransferValidatorTest` | `validateRejectsDailyLimitExceeded` | @ParameterizedTest, @CsvSource | todaySpent + amount = 50000.01 (40000.00 + 10000.01; 0.00 + 50000.01) → DAILY_LIMIT_EXCEEDED | АО | КТ | Прогін 01.12: зелений |
| 11 | `BL-40` | `TransferValidatorTest` | `validateRejectsSameAccountAndCollectsMultipleErrors` | @Test, assertAll | Однакові IBAN → SAME_ACCOUNT; кілька порушень одночасно → усі коди в списку | АО | СМ | Прогін 01.12: зелений |
| 12 | `BL-50` | `TransferValidatorTest` | `isValidIbanChecksUaFormatBoundaries` | @ParameterizedTest, @CsvSource | true: UA і 27 цифр. false: 26 і 28 цифр, ua малими, PL, літери, пробіли, порожній рядок, null | АО | СМ | Прогін 01.12: зелений |
| 13 | `BL-50, BL-60` | `TransferValidatorTest` | `validateChecksBothIbansFormatOffline` | @Test, assertAll | Невалідний from → INVALID_FROM_IBAN; невалідний to → INVALID_TO_IBAN; формально правильні, але вигадані IBAN приймаються (BL-60: лише формат, без реєстру) | АО | СМ | Прогін 01.12: **червоний → MOD-06** |
| 14 | `BL-70` | `AccountLedgerTest` | `newLedgerHasZeroBalanceAndEmptyHistory` | @Test, assertAll | balance() = 0.00, scale 2; history() порожня | ІТ | СМ | Прогін 01.12: зелений |
| 15 | `BL-70` | `AccountLedgerTest` | `depositIncreasesBalanceAndRoundsHalfUp` | @ParameterizedTest, @CsvSource | Внесення 0.01 / 100.50 / 10.005 → balance зі шкалою 2 за HALF_UP | ІТ | СМ | Прогін 01.12: зелений |
| 16 | `BL-70` | `AccountLedgerTest` | `withdrawWithinAndAtExactBalanceSucceeds` | @Test, assertAll | Часткове зняття 100.00 → 59.75; зняття рівно до нуля 59.75 → 0.00 | ІТ | СМ | Прогін 01.12: **червоний → MOD-04** |
| 17 | `BL-70` | `AccountLedgerTest` | `withdrawAboveBalanceThrowsIllegalStateAndKeepsState` | @Test, assertAll | balance + 0.01 → IllegalStateException, баланс та історія незмінні | АО | СМ | Прогін 01.12: зелений |
| 18 | `BL-70` | `AccountLedgerTest` | `nonPositiveAmountsThrowIllegalArgumentAndKeepState` | @ParameterizedTest, @ValueSource | 0 / 0.00 / -0.01 / -100.00 у deposit і withdraw → IllegalArgumentException, стан незмінний | АО | СМ | Прогін 01.12: зелений |
| 19 | `BL-75` | `AccountLedgerTest` | `historyPreservesOldestFirstOrderAndExcludesRejected` | @Test, assertAll | deposit 100.00 → withdraw 40.25 → відхилене withdraw 100.00: 2 записи, порядок від найстарішої, точні type, amount і balanceAfter, список незмінюваний | ТА | СМ | Прогін 01.12: **червоний → MOD-03** |
| 20 | `BL-80` | `AccountLedgerTest` | `nullAmountsThrowIllegalArgumentAndKeepState` | @Test, assertAll | deposit(null) і withdraw(null) → IllegalArgumentException, баланс та історія незмінні | ТА | СМ | Прогін 01.12: зелений |
| 21 | `BL-70` | `AccountLedgerTest` | `depositAndWithdrawSequenceKeepsBalanceConsistent` | @Test, assertAll | deposit 500.00 → withdraw 200.00 → withdraw 100.50: баланс 199.50, три записи з правильним balanceAfter | АО | СМ | Прогін 01.12: зелений |
| 22 | `BL-20` | `LoanCalculatorTest` | `totalInterestSubtractsPrincipalExactly` | @Test | P = 1000 без копійок; r 12; n 12 → 66.20, шкала 2 (r кратна 12 і n = 12 — поза MOD-01 і MOD-02) | АО | КТ | Прогін 01.12: зелений |
| 23 | `BL-20` | `LoanCalculatorTest` | `totalInterestMatchesTestPlanControlExample` | @Test | Контрольний приклад плану тестування: 100000; 20; 12 → переплата 11161.40 (A = 9263.45). Ставка не кратна 12, тож видно зміщення з BL-10 | АО | СМ | Прогін 01.12: **червоний → MOD-02** |
| 24 | `BL-70` | `AccountLedgerTest` | `withdrawAtExactBalanceSucceeds` | @Test, assertAll | Зняття суми, що дорівнює балансу, дозволене (amount ≤ balance), баланс стає 0.00 | ІТ | СМ | Вилучено: дублює рядок 16 |

## Результат прогону 01.12.2026

`mvn clean test -DexcludedGroups=none`, гілка `sprint4`: юніт-тести — **64 запуски, 10 падінь, 0 помилок**
(разом з UI — 74 / 13 / 0). Повний протокол — `docs/surefire-summary.md`.

| Підсумок | Значення |
|---|---|
| Юніт-тестів (параметризований = 1) | 23 (норматив ≥ 20) |
| Зелених / червоних | 16 / 7 |
| Знайдено дефектів модуля | 6 із 6 закладених (норматив ≥ 5): MOD-01 … MOD-06 |
| BL-вимог без тесту | немає (BL-10 … BL-80, включно з BL-60, BL-75) |

Попередній прогін 24.11.2026 (робоча копія ТА, 16 запусків, 6 падінь: MOD-01…03) — у `docs/surefire-summary.md`.
