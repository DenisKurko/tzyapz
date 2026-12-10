# Матриця покриття BL-вимог · Спринт 4 · «ФінКит»

- **Продукт:** П2 «ФінКит» · **Модуль:** `ua.kpi.tzyapz.finkit` v1.0.0
- **Еталон:** SRS 1.1, розділ 5, вимоги `BL-10` … `BL-80`
- **Автор матриці:** Лук'яненко Арсеній (ТА) · **Оновлено:** 10.12.2026

## Розподіл тестів за ролями

| Роль | Тестів | Тест-класи | Рецензент |
|---|---:|---|---|
| Тест-аналітик (ТА) | 5 | `LoanCalculatorTest`, `AccountLedgerTest` | АО |
| Аудитор-опонент (АО) | 10 | `LoanCalculatorTest`, `AccountLedgerTest`, `TransferValidatorTest` | не проводилась (R8) |
| Скрам-майстер / рецензент (СМ) | 5 | `TransferValidatorTest` (7–10), `LoanCalculatorTest` (22); перші версії 7–10, 22 — АО, 01.12 | АО |
| Керівник тестування (КТ) | 0 | — (рядки 11–13 виконав АО) | — |
| Інженер з тестування (ІТ) | 3 | `AccountLedgerTest` (рядок 21 виконав АО, рядок 24 вилучено) | АО |
| **Разом** | **23** | норматив ≥20 для п'яти осіб | |

## Матриця BL-вимога → правило → тест → рецензент

| № | BL | Тест-клас | Тест-метод | Тип | Правило, дані та межі | Автор | Рецензент | Статус |
|:--:|---|---|---|---|---|:--:|:--:|---|
| 1 | `BL-10` | `LoanCalculatorTest` | `monthlyPaymentCalculatesAndRoundsHalfUp` | @ParameterizedTest, @CsvSource | 100000; 12; 12 → 8884.88 · 100000; 10; 12 → 8791.59 · 50000; 7; 24 → 2238.63; HALF_UP, scale 2 | ТА | АО | Прогін 10.12: **червоний → MOD-02** |
| 2 | `BL-20` | `LoanCalculatorTest` | `totalInterestUsesRoundedMonthlyPayment` | @ParameterizedTest, @CsvSource | A·n − P від округленого A: 100000; 12; 12 → 6618.56 · 200000; 24; 12 → 26943.04 · 500000; 36; 6 → 53792.50 | ТА | АО | Прогін 10.12: зелений |
| 3 | `BL-30` | `LoanCalculatorTest` | `loanMethodsAcceptInclusiveBoundaries` | @ParameterizedTest, @CsvSource | Межі включно: P 1000.00 / 1000.01 / 999999.99 / 1000000.00 · n 3 / 60 · r 5 / 40 | ТА | АО | Прогін 10.12: **червоний → MOD-01** |
| 4 | `BL-30` | `LoanCalculatorTest` | `monthlyPaymentOutOfBoundsThrows` | @ParameterizedTest, @CsvSource | Поза межами → IllegalArgumentException: P 999.99 і 1000000.01 · n 2 і 61 · r 4.99 і 40.01 | АО | — | Прогін 10.12: зелений |
| 5 | `BL-30` | `LoanCalculatorTest` | `totalInterestOutOfBoundsThrows` | @ParameterizedTest, @CsvSource | Те саме для totalInterest: P 999.99 / 1000000.01 · n 2 / 61 · r 4.99 / 40.01 | АО | — | Прогін 10.12: зелений |
| 6 | `BL-80` | `LoanCalculatorTest` | `loanMethodsRejectNullArguments` | @Test, assertAll | null для principal і annualRatePercent в обох методах → IllegalArgumentException | АО | — | Прогін 10.12: зелений |
| 7 | `BL-40` | `TransferValidatorTest` | `validateAllowsValidAndBoundaryTransfers` | @ParameterizedTest, @CsvSource | Дозволено: звичайний переказ, amount 0.01, amount == balance, todaySpent + amount = 49999.99 і 50000.00 → порожній список | СМ | АО | Прогін 10.12: **червоний → MOD-05** |
| 8 | `BL-40` | `TransferValidatorTest` | `validateRejectsNonPositiveAmount` | @ParameterizedTest, @ValueSource | 0.00, -0.01, -100.00 → AMOUNT_NOT_POSITIVE | СМ | АО | Прогін 10.12: зелений |
| 9 | `BL-40` | `TransferValidatorTest` | `validateRejectsAmountAboveBalance` | @Test | amount = balance + 0.01 (5000.01 при 5000.00) → INSUFFICIENT_FUNDS | СМ | АО | Прогін 10.12: зелений |
| 10 | `BL-40` | `TransferValidatorTest` | `validateRejectsDailyLimitExceeded` | @ParameterizedTest, @CsvSource | todaySpent + amount = 50000.01 (40000.00 + 10000.01; 0.00 + 50000.01) → DAILY_LIMIT_EXCEEDED | СМ | АО | Прогін 10.12: зелений |
| 11 | `BL-40` | `TransferValidatorTest` | `validateRejectsSameAccountAndCollectsMultipleErrors` | @Test, assertAll | Однакові IBAN → SAME_ACCOUNT; кілька порушень одночасно → усі коди в списку | АО | — | Прогін 10.12: зелений |
| 12 | `BL-50` | `TransferValidatorTest` | `isValidIbanChecksUaFormatBoundaries` | @ParameterizedTest, @CsvSource | true: UA і 27 цифр. false: 26 і 28 цифр, ua малими, PL, літери, пробіли, порожній рядок, null | АО | — | Прогін 10.12: зелений |
| 13 | `BL-50, BL-60` | `TransferValidatorTest` | `validateChecksBothIbansFormatOffline` | @Test, assertAll | Невалідний from → INVALID_FROM_IBAN; невалідний to → INVALID_TO_IBAN; формально правильні, але вигадані IBAN приймаються (BL-60: лише формат, без реєстру) | АО | — | Прогін 10.12: **червоний → MOD-06** |
| 14 | `BL-70` | `AccountLedgerTest` | `newLedgerHasZeroBalanceAndEmptyHistory` | @Test, assertAll | balance() = 0.00, scale 2; history() порожня | ІТ | АО | Прогін 10.12: зелений |
| 15 | `BL-70` | `AccountLedgerTest` | `depositIncreasesBalanceAndRoundsHalfUp` | @ParameterizedTest, @CsvSource | Внесення 0.01 / 100.50 / 10.005 → balance зі шкалою 2 за HALF_UP | ІТ | АО | Прогін 10.12: зелений |
| 16 | `BL-70` | `AccountLedgerTest` | `withdrawWithinAndAtExactBalanceSucceeds` | @Test, assertAll | Часткове зняття 100.00 → 59.75; зняття рівно до нуля 59.75 → 0.00 | ІТ | АО | Прогін 10.12: **червоний → MOD-04** |
| 17 | `BL-70` | `AccountLedgerTest` | `withdrawAboveBalanceThrowsIllegalStateAndKeepsState` | @Test, assertAll | balance + 0.01 → IllegalStateException, баланс та історія незмінні | АО | — | Прогін 10.12: зелений |
| 18 | `BL-70` | `AccountLedgerTest` | `nonPositiveAmountsThrowIllegalArgumentAndKeepState` | @ParameterizedTest, @ValueSource | 0 / 0.00 / -0.01 / -100.00 у deposit і withdraw → IllegalArgumentException, стан незмінний | АО | — | Прогін 10.12: зелений |
| 19 | `BL-75` | `AccountLedgerTest` | `historyPreservesOldestFirstOrderAndExcludesRejected` | @Test, assertAll | deposit 100.00 → withdraw 40.25 → відхилене withdraw 100.00: 2 записи, порядок від найстарішої, точні type, amount і balanceAfter, список незмінюваний | ТА | АО | Прогін 10.12: **червоний → MOD-03** |
| 20 | `BL-80` | `AccountLedgerTest` | `nullAmountsThrowIllegalArgumentAndKeepState` | @Test, assertAll | deposit(null) і withdraw(null) → IllegalArgumentException, баланс та історія незмінні | ТА | АО | Прогін 10.12: зелений |
| 21 | `BL-70` | `AccountLedgerTest` | `depositAndWithdrawSequenceKeepsBalanceConsistent` | @Test, assertAll | deposit 500.00 → withdraw 200.00 → withdraw 100.50: баланс 199.50, три записи з правильним balanceAfter | АО | — | Прогін 10.12: зелений |
| 22 | `BL-20` | `LoanCalculatorTest` | `totalInterestSubtractsPrincipalExactly` | @Test | P = 1000 без копійок; r 12; n 12 → 66.20 (A = 88.85). Дані змінено за R3, 10.12 | СМ | АО | Прогін 10.12: зелений (04.12 — червоний → MOD-01, дані до R3) |
| 23 | `BL-20` | `LoanCalculatorTest` | `totalInterestMatchesTestPlanControlExample` | @Test | Контрольний приклад плану тестування: 100000; 20; 12 → переплата 11161.40 (A = 9263.45). Ставка не кратна 12, тож видно зміщення з BL-10 | АО | — | Прогін 10.12: **червоний → MOD-02** |
| 24 | `BL-70` | `AccountLedgerTest` | `withdrawAtExactBalanceSucceeds` | @Test, assertAll | Зняття суми, що дорівнює балансу, дозволене (amount ≤ balance), баланс стає 0.00 | ІТ | АО | Вилучено: дублює рядок 16 |

## Рецензування за чек-листом 5.3

| № | Де | Зауваження | Пункт 5.3 | Хто виправив | Стан |
|---|---|---|---|---|---|
| R1 | `AccountLedgerTest` (ІТ), рядок 16 | Дефект проявлявся як Error (неочікуваний виняток), а не Failure | 5, 8 | АО: `assertDoesNotThrow` | виправлено 01.12 |
| R2 | рядок 24 (ІТ) | Дублює рядок 16 | 6 | вилучено з матриці | виправлено 01.12 |
| R3 | `LoanCalculatorTest.totalInterestSubtractsPrincipalExactly` (рядок 22) | Дані 1000; 5; 3: n = 3 падає через MOD-01, а після його виправлення r = 5 (не кратна 12) — через MOD-02; правило «віднімається саме P» ізольовано не перевіряється. Рекомендовано r = 12, n = 12 (→ 66.20) | 1, 2 | АО: r 12, n 12 → 66.20 | виправлено 10.12; тест має одну причину впасти |
| R4 | `TransferValidatorTest` (СМ), коміт 02.12 | Файл замінено завантаженням через вебінтерфейс: випадково видалено рядки 11–13 (у т. ч. єдиний тест MOD-06) | 8 | АО: рядки 11–13 відновлено | виправлено 04.12 |
| R5 | `TransferValidatorTest` (СМ), рядок 7 | Коментар «червоний: MOD-04» — має бути MOD-05 | 8 | АО | виправлено 04.12 |
| R6 | `LoanCalculatorTest` (ТА), рядки 1, 3 | Немає ID звіту біля червоних тестів (у коміті 02.12 коментарі зникли вдруге) | 8 | АО | виправлено 01.12, 04.12 |
| R7 | `ParaBankUiTest` (ІТ) | TC-005, TC-026, TC-028 не відповідали кейсам спринта 3; TC-020 переказував у мінус; не headless | 1, 7 | АО | виправлено 01.12 |
| R8 | усі тест-класи | Позначки рецензента не відповідали дійсності: у рядках ТА та ІТ стояв СМ, хоча зауваження R1, R2, R6, R7 робив АО; у рядках АО (4–6, 11–13, 17, 18, 21, 23) рецензента вказано, але рецензії не було (audit.md §3–4, task-board задача 21, PR #17 без рецензії) | 6 | АО | виправлено 10.12: рецензент рядків ТА, ІТ і СМ — АО; тести АО іншим учасником не рецензовані |
| R9 | `ParaBankUiTest` (ІТ), TC-004, TC-013, TC-014, TC-024 | Прогони 10.12: Error `StaleElementReferenceException` у TC-014, потім у TC-013 — посилання на `#rightPanel` / `#leftPanel` бралося до переходу сторінки, а очікування не ігнорували перемальовування панелей | 5, 6, 8 | АО: панелі шукаються після очікування сторінки; `wait.ignoring(StaleElementReferenceException.class)` у `setUp` | виправлено 10.12 |

## Результат прогону 10.12.2026

`mvn clean test -DexcludedGroups=none`, гілка `master`: юніт-тести — **64 запуски, 10 падінь, 0 помилок**
(разом з UI — 74 / 12 / 0, 1 пропущено). Повний протокол — `docs/surefire-summary.md`.

| Підсумок | Значення |
|---|---|
| Юніт-тестів (параметризований = 1) | 23 (норматив ≥ 20) |
| Зелених / червоних | 16 / 7 |
| Знайдено дефектів модуля | 6 із 6 закладених (норматив ≥ 5): MOD-01 … MOD-06 |
| BL-вимог без тесту | немає (BL-10 … BL-80, включно з BL-60, BL-75) |

Попередні прогони (24.11 – 04.12, три прогони 10.12 до R9) — у `docs/surefire-summary.md`.
