# Протокол запуску · Спринт 4 · «ФінКит»

## Підсумковий прогін

| Параметр | Значення |
|---|---|
| Дата і час | 01.12.2026, 22:26 (Europe/Kyiv) |
| Гілка | `sprint4` |
| Команда | `mvn clean test -DexcludedGroups=none` (з `docs/sprint4/`) |
| Maven | Apache Maven 3.10.0 |
| JDK | OpenJDK 17.0.21.1 (Arch Linux), `/usr/lib/jvm/java-17-openjdk` |
| ОС | Linux 7.3.6-3-cachyos (CachyOS), amd64 |
| Браузер UI-тестів | Chrome for Testing 158.0.8127.88 (завантажено Selenium Manager), headless |
| Модуль | `ua.kpi.tzyapz.finkit` v1.0.0 |
| Demo | https://parabank.parasoft.com/parabank/, стан на 01.12.2026 |
| Результат | **Tests run: 74, Failures: 13, Errors: 0, Skipped: 0 — BUILD FAILURE** (очікувано: усі 13 падінь — зареєстровані дефекти) |

## По класах

| Клас | Тег | Tests run | Failures | Errors | Skipped | Час |
|---|---|---:|---:|---:|---:|---:|
| `ExampleTest` | — | 2 | 0 | 0 | 0 | 0.026 s |
| `LoanCalculatorTest` | unit | 27 | 6 | 0 | 0 | 0.033 s |
| `TransferValidatorTest` | unit | 22 | 2 | 0 | 0 | 0.016 s |
| `AccountLedgerTest` | unit | 13 | 2 | 0 | 0 | 0.058 s |
| `ui.ParaBankUiTest` | ui | 10 | 3 | 0 | 0 | 50.03 s |
| **Разом** | | **74** | **13** | **0** | **0** | |

Параметризований метод дає один запуск на кожен набір даних, тому запусків більше, ніж тест-методів (у матриці — 23 юніт-тести, у `ui-scenarios.md` — 10 UI-тестів).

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
| 12 | `ParaBankUiTest.searchByDateRange` (TC-026) | «Invalid date format» на ДД.ММ.РРРР | BUG-012 (спринт 3) |
| 13 | `ParaBankUiTest.loanRequestWithTwentyPercentDownPaymentIsApproved` (TC-028) | «Error! An internal error has occurred and has been logged.» | BUG-024 |

Зелений UI-тест, що варто відзначити: TC-014 (`loginWithWrongPasswordShowsError`) — 01.12.2026 demo показало «could not be verified»; BUG-021 спринта 3 цього дня не відтворився.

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
| 01.12.2026, 21:58 | `sprint4` після зведення | `mvn clean test` | 64 / 10 / 0 — MOD-01…06 |
| 01.12.2026, 22:05 | `sprint4`, лише UI | `mvn test -DexcludedGroups=none -Dtest=ParaBankUiTest` | 10 / 2 / 1 — Error у TC-028 (тест чекав лише на успішну відповідь); виправлено, далі — BUG-024 |
