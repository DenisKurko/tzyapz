# Протокол запуску · Спринт 4 · «ФінКит»

## Підсумковий прогін

| Параметр | Значення |
|---|---|
| Дата і час | 04.12.2026, 00:53 (Europe/Kyiv) |
| Гілка | `sprint4` (після злиття `CM-sprint4` і рецензії R4–R6) |
| Команда | `mvn clean test -DexcludedGroups=none` (з `docs/sprint4/`) |
| Maven | Apache Maven 3.10.0 |
| JDK | OpenJDK 17.0.21.1 (Arch Linux), `/usr/lib/jvm/java-17-openjdk` |
| ОС | Linux 7.3.6-3-cachyos (CachyOS), amd64 |
| Браузер UI-тестів | Chrome for Testing 158.0.8127.107 (Selenium Manager), headless; Selenium 4.21.0 |
| Модуль | `ua.kpi.tzyapz.finkit` v1.0.0 |
| Demo | https://parabank.parasoft.com/parabank/, стан на 04.12.2026 (стартовий баланс рахунку 515.50) |
| Результат | **Tests run: 74, Failures: 15, Errors: 0, Skipped: 0 — BUILD FAILURE** (очікувано: кожне падіння — зареєстрований дефект) |

## По класах

| Клас | Тег | Tests run | Failures | Errors | Skipped | Час |
|---|---|---:|---:|---:|---:|---:|
| `ExampleTest` | — | 2 | 0 | 0 | 0 | 0.025 s |
| `LoanCalculatorTest` | unit | 27 | 7 | 0 | 0 | 0.036 s |
| `TransferValidatorTest` | unit | 22 | 2 | 0 | 0 | 0.019 s |
| `AccountLedgerTest` | unit | 13 | 2 | 0 | 0 | 0.062 s |
| `ui.ParaBankUiTest` | ui | 10 | 4 | 0 | 0 | 47.47 s |
| **Разом** | | **74** | **15** | **0** | **0** | |

Юніт-частина: 64 запуски, 11 падінь. Параметризований метод дає один запуск на кожен набір даних,
тому запусків більше, ніж тест-методів (у матриці — 23 юніт-тести, у `ui-scenarios.md` — 10 UI-тестів).

## Червоні тести і звіти

| # | Тест | Фактично | Звіт |
|---:|---|---|---|
| 1–3 | `LoanCalculatorTest.loanMethodsAcceptInclusiveBoundaries` [1], [2], [6] (n = 3) | `IllegalArgumentException: Строк має бути в межах 3..60 місяців` | MOD-01 |
| 4 | `LoanCalculatorTest.totalInterestSubtractsPrincipalExactly` (рядок 22, n = 3) | `IllegalArgumentException` на допустимій межі n = 3 | MOD-01 |
| 5–6 | `LoanCalculatorTest.monthlyPaymentCalculatesAndRoundsHalfUp` [2], [3] | 8789.73 замість 8791.59; 2237.72 замість 2238.63 | MOD-02 |
| 7 | `LoanCalculatorTest.totalInterestMatchesTestPlanControlExample` | 11184.44 замість 11161.40 | MOD-02 |
| 8 | `AccountLedgerTest.historyPreservesOldestFirstOrderAndExcludesRejected` | першим `WITHDRAWAL`, очікували `DEPOSIT` | MOD-03 |
| 9 | `AccountLedgerTest.withdrawWithinAndAtExactBalanceSucceeds` | `IllegalStateException: Овердрафт заборонено…` на зняття рівно балансу | MOD-04 |
| 10 | `TransferValidatorTest.validateAllowsValidAndBoundaryTransfers` [5] | `[DAILY_LIMIT_EXCEEDED]` на 40 000.00 + 10 000.00 | MOD-05 |
| 11 | `TransferValidatorTest.validateChecksBothIbansFormatOffline` | `[]` замість `[INVALID_TO_IBAN]` | MOD-06 |
| 12 | `ParaBankUiTest.emptyLastNameShowsErrorAndKeepsValues` (TC-005) | Password і Confirm порожні після помилки валідації | BUG-016 (спринт 3) |
| 13 | `ParaBankUiTest.loginWithWrongPasswordShowsError` (TC-014) | хибний пароль → `overview.htm`, «Welcome John Smith» | BUG-001 (спринт 3) |
| 14 | `ParaBankUiTest.payBillToNewPayee` (TC-024) | «Bill Payment … was successful», баланс 515.50 замість 465.50 | BUG-002 (спринт 3) |
| 15 | `ParaBankUiTest.searchByDateRange` (TC-026) | «Invalid date format» на ДД.ММ.РРРР | BUG-012 (спринт 3) |

TC-028 (`loanRequestWithTwentyPercentDownPaymentIsApproved`) цього дня зелений: заявку схвалено, BUG-024 (01.12) не відтворився — звіт позначено як нестабільний.
Решта UI-тестів зелені: TC-004, TC-013, TC-016, TC-018, TC-020.

## Selenium IDE

| Параметр | Значення |
|---|---|
| Проєкт | `selenium-ide/sprint4-IT.side`, тест «TC-004 Реєстрація нового клієнта» |
| Інструмент | Selenium IDE 4.1.0-beta.3 (застосунок, вбудований Chromium) |
| Результат | 01.12.2026 — пройдено: «Welcome gtide…», «Your account was created successfully» |
| Експорт | `selenium-ide/export/` — Java JUnit (чернетка, не збирається Maven) |

Розширення Selenium IDE 3.x для Firefox 159 не виконує команду `type` (`initKeyEvent is not a function`), тому використано застосунок Selenium IDE 4.

## Попередні прогони

| Дата | Гілка / стан | Команда | Результат |
|---|---|---|---|
| 24.11.2026 | робоча копія ТА | `mvn -B test` | 16 / 6 / 0 — MOD-01…03 |
| 28.11.2026 | `AO-sprint4` | `mvn clean test` | 35 / 7 / 0 |
| 01.12.2026, 21:58 | `sprint4` після зведення АО та ІТ | `mvn clean test` | 64 / 10 / 0 — MOD-01…06 |
| 01.12.2026, 22:05 | `sprint4`, лише UI | `-Dtest=ParaBankUiTest` | 10 / 2 / 1 — Error у TC-028 (тест чекав лише на успішну відповідь); виправлено |
| 01.12.2026, 22:26 | `sprint4` | `mvn clean test -DexcludedGroups=none` | 74 / 13 / 0 — UI: TC-005 (BUG-016), TC-026 (BUG-012), TC-028 (BUG-024); Chrome for Testing 158.0.8127.88 |
| 04.12.2026, 00:45 | `sprint4` після злиття `CM-sprint4` | `mvn clean test -DexcludedGroups=none` | 74 / 14 / 1 — Error у TC-014 (тест чекав лише на повідомлення про помилку); виправлено; TC-024 → BUG-002 підтверджено вручну |
