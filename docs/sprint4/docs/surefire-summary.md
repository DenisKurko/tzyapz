# Протокол запуску · Спринт 4 · «ФінКит»

## Підсумковий прогін

| Параметр | Значення |
|---|---|
| Дата і час | 10.12.2026, 09:41 (Europe/Kyiv) |
| Гілка | `master` (після рецензії R3, R8, R9) |
| Команда | `mvn clean test -DexcludedGroups=none` (з `docs/sprint4/`) |
| Maven | Apache Maven 3.10.0 |
| JDK | openjdk version "17.0.21.1" 2026-11-17 |
| ОС | Linux 7.3.6-3-cachyos (CachyOS), amd64 |
| Браузер UI-тестів | Chrome for Testing 160.0.8195.19 (Selenium Manager), headless; Selenium 4.21.0 |
| Модуль | `ua.kpi.tzyapz.finkit` v1.0.0 |
| Demo | https://parabank.parasoft.com/parabank/, стан на 10.12.2026 (стартовий баланс рахунку 100.00) |
| Результат | **Tests run: 74, Failures: 12, Errors: 0, Skipped: 1 — BUILD FAILURE** (очікувано: кожне падіння — зареєстрований дефект) |

## По класах

| Клас | Тег | Tests run | Failures | Errors | Skipped | Час |
|---|---|---:|---:|---:|---:|---:|
| `ExampleTest` | — | 2 | 0 | 0 | 0 | 0.031 s |
| `LoanCalculatorTest` | unit | 27 | 6 | 0 | 0 | 0.032 s |
| `TransferValidatorTest` | unit | 22 | 2 | 0 | 0 | 0.022 s |
| `AccountLedgerTest` | unit | 13 | 2 | 0 | 0 | 0.068 s |
| `ui.ParaBankUiTest` | ui | 10 | 2 | 0 | 1 | 83.43 s |
| **Разом** | | **74** | **12** | **0** | **1** | |

Юніт-частина: 64 запуски, 10 падінь. Параметризований метод дає один запуск на кожен набір даних,
тому запусків більше, ніж тест-методів (у матриці — 23 юніт-тести, у `ui-scenarios.md` — 10 UI-тестів).

## Червоні тести і звіти

| # | Тест | Фактично | Звіт |
|---:|---|---|---|
| 1–3 | `LoanCalculatorTest.loanMethodsAcceptInclusiveBoundaries` [1], [2], [6] (n = 3) | `IllegalArgumentException: Строк має бути в межах 3..60 місяців` | MOD-01 |
| 4–5 | `LoanCalculatorTest.monthlyPaymentCalculatesAndRoundsHalfUp` [2], [3] | 8789.73 замість 8791.59; 2237.72 замість 2238.63 | MOD-02 |
| 6 | `LoanCalculatorTest.totalInterestMatchesTestPlanControlExample` | 11184.44 замість 11161.40 | MOD-02 |
| 7 | `AccountLedgerTest.historyPreservesOldestFirstOrderAndExcludesRejected` | першим `WITHDRAWAL`, очікували `DEPOSIT` | MOD-03 |
| 8 | `AccountLedgerTest.withdrawWithinAndAtExactBalanceSucceeds` | `IllegalStateException: Овердрафт заборонено…` на зняття рівно балансу | MOD-04 |
| 9 | `TransferValidatorTest.validateAllowsValidAndBoundaryTransfers` [5] | `[DAILY_LIMIT_EXCEEDED]` на 40 000.00 + 10 000.00 | MOD-05 |
| 10 | `TransferValidatorTest.validateChecksBothIbansFormatOffline` | `[]` замість `[INVALID_TO_IBAN]` | MOD-06 |
| 11 | `ParaBankUiTest.emptyLastNameShowsErrorAndKeepsValues` (TC-005) | Password і Confirm порожні після помилки валідації | BUG-016 (спринт 3) |
| 12 | `ParaBankUiTest.searchByDateRange` (TC-026) | «Invalid date format» на ДД.ММ.РРРР, таблиці операцій немає | BUG-012 (спринт 3) |

`LoanCalculatorTest.totalInterestSubtractsPrincipalExactly` (рядок 22) зелений: дані змінено за R3 (r 12, n 12 → 66.20),
тест більше не залежить від MOD-01 і MOD-02.

Пропущено: TC-028 (`loanRequestWithTwentyPercentDownPaymentIsApproved`) — передумова `assumeTrue` «на рахунку ≥ 200.00»
не виконується: новий клієнт demo цього дня отримує 100.00. BUG-024 перевірити не вдалося.

Зелені UI-тести: TC-004, TC-013, TC-014, TC-016, TC-018, TC-020, TC-024. BUG-001 (TC-014) і BUG-002 (TC-024) цього дня
не відтворилися; обидва дефекти спринта 3 нестабільні (04.12 відтворені, див. `defect-drafts.md`).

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
| 04.12.2026, 00:53 | `sprint4` | `mvn clean test -DexcludedGroups=none` | 74 / 15 / 0 — UI: TC-005, TC-014, TC-024, TC-026; підсумковий прогін до рецензії рев'ю |
| 10.12.2026, 09:26 | `master`, R3 і зміни даних UI-тестів (TC-016, 018, 020, 024) | `mvn clean test -DexcludedGroups=none` | 74 / 13 / 1, Skipped 1 — нові перевірки TC-016 (Error, розбір Total) і TC-020 (переказ 200.00 при балансі 100.00) не працюють на поточному demo; зміни відкликано |
| 10.12.2026, 09:33 | `master`, R3 | `mvn clean test -DexcludedGroups=none` | 74 / 12 / 1, Skipped 1 — Error у TC-014 (`StaleElementReferenceException`); R9 |
| 10.12.2026, 09:37 | `master`, R3, R9 (лише TC-014) | `mvn clean test -DexcludedGroups=none` | 74 / 12 / 1, Skipped 1 — Error у TC-013 (`StaleElementReferenceException`); R9 поширено на TC-004, 013, 024 |
