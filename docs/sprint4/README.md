# «ФінКит» · Спринт 4 — автотести модуля бізнес-логіки v1

Юніт-тести JUnit 5 для модуля `ua.kpi.tzyapz.finkit` (класи `LoanCalculator`, `TransferValidator`,
`AccountLedger`) за вимогами BL-10 … BL-80 SRS 1.1 і WebDriver-тести ключових сценаріїв спринта 3
(demo ParaBank). Модуль скопійовано з пакета без змін: `code/modules/finkit/v1`.

## Що потрібно

| Інструмент | Версія | Перевірка |
|---|---|---|
| JDK | 17 | `java -version` |
| Maven | 3.9 | `mvn -v` (рядок `Java version: 17…`) |
| Git | будь-яка | `git --version` |
| Chrome | актуальна | лише для UI-тестів; драйвер завантажує Selenium Manager |

Під час першого запуску Maven завантажує залежності (JUnit 5.10.2, Selenium 4.21.0), тож потрібен інтернет.

## Збирання і запуск

Усі команди виконуються з теки `docs/sprint4/`, де лежить `pom.xml`:

```bash
git clone https://github.com/DenisKurko/tzyapz.git
cd tzyapz
git switch sprint4                               # до злиття в master тека docs/sprint4 є лише в цій гілці
cd docs/sprint4
mvn clean test                                   # усі юніт-тести (тег ui виключено в pom.xml)
mvn test -Dtest=LoanCalculatorTest               # один клас
mvn test -Dtest='LoanCalculatorTest#monthlyPaymentOutOfBoundsThrows'   # один метод
mvn test -DexcludedGroups=none                   # юніт- і UI-тести разом
mvn test -DexcludedGroups=none -Dtest=ParaBankUiTest                    # лише UI-тести (headless)
mvn test -DexcludedGroups=none -Dtest='ParaBankUiTest#registerNewCustomer' -Dheadless=false   # один UI-тест з вікном браузера
```

UI-тести працюють з публічним demo https://parabank.parasoft.com/parabank/ і потребують інтернету та Chrome.
Кожен тест реєструє нового клієнта з унікальним логіном (до 20 символів, латиницею).

Попередження `Unable to find CDP implementation matching 158` у виводі UI-тестів можна ігнорувати: Selenium 4.21.0
не має модуля DevTools для Chrome 158, але тести DevTools не використовують, і на результат це не впливає.

## Очікуваний результат на модулі v1

`BUILD FAILURE` — це очікуваний результат: у модулі є закладені дефекти, і тести, що їх фіксують, лишаються
червоними до виправлення у v2 (спринт 5). Інших падінь і `Errors` бути не повинно.

| Червоний тест | Вимога | Звіт |
|---|---|---|
| `LoanCalculatorTest.loanMethodsAcceptInclusiveBoundaries` (3 набори з n = 3) | BL-30 | MOD-01 |
| `LoanCalculatorTest.monthlyPaymentCalculatesAndRoundsHalfUp` (2 набори) | BL-10 | MOD-02 |
| `LoanCalculatorTest.totalInterestMatchesTestPlanControlExample` | BL-20 | MOD-02 |
| `LoanCalculatorTest.totalInterestSubtractsPrincipalExactly` (n = 3) | BL-20, BL-30 | MOD-01 |
| `AccountLedgerTest.historyPreservesOldestFirstOrderAndExcludesRejected` | BL-75 | MOD-03 |
| `AccountLedgerTest.withdrawWithinAndAtExactBalanceSucceeds` | BL-70 | MOD-04 |
| `TransferValidatorTest.validateAllowsValidAndBoundaryTransfers` (набір 50 000.00) | BL-40 | MOD-05 |
| `TransferValidatorTest.validateChecksBothIbansFormatOffline` | BL-50 | MOD-06 |

UI-тести (`-DexcludedGroups=none`) працюють зі спільним demo ParaBank, стан якого змінюється між днями, тому набір червоних UI-тестів може відрізнятися від прогону до прогону. Кожен червоний UI-тест відповідає зареєстрованому дефекту demo:

| UI-тест | Тест-кейс | Звіт | Коли червоний |
|---|---|---|---|
| `ParaBankUiTest.emptyLastNameShowsErrorAndKeepsValues` | TC-005 (U-20) | BUG-016 (спринт 3) | 01.12, 04.12 |
| `ParaBankUiTest.loginWithWrongPasswordShowsError` | TC-014 (F-20) | BUG-001 (спринт 3) | 04.12 |
| `ParaBankUiTest.payBillToNewPayee` | TC-024 (F-80) | BUG-002 (спринт 3) | 04.12 |
| `ParaBankUiTest.searchByDateRange` | TC-026 (F-90) | BUG-012 (спринт 3) | 01.12, 04.12 |
| `ParaBankUiTest.loanRequestWithTwentyPercentDownPaymentIsApproved` | TC-028 (F-110) | BUG-024 | 01.12 |

Звіти про дефекти модуля і нові дефекти demo: `docs/defect-drafts.md`; вкладення — `docs/attachments/`.

## Звіти Surefire

Після запуску звіти лежать у `target/surefire-reports/`:

- `*.txt` — підсумок по класу і трасування падінь;
- `TEST-*.xml` — кожен запуск з назвою `@DisplayName` і часом.

Тека `target/` не комітиться (`.gitignore`). Протокол підсумкового прогону — `docs/surefire-summary.md`.

## Структура

```
sprint4/
├── README.md
├── .gitignore
├── pom.xml                     # JDK 17, JUnit 5.10.2, Selenium 4.21.0, Surefire 3.2.5
├── docs/
│   ├── coverage-matrix.md      # BL-вимога → правило → тест → автор → рецензент
│   ├── ui-scenarios.md         # TC спринта 3 → кроки, локатори, очікування
│   ├── defect-drafts.md        # MOD-01 … MOD-06 (модуль), BUG-024 (demo)
│   ├── surefire-summary.md     # протокол запуску: дата, команда, середовище, підсумок, червоні тести → звіти
│   └── attachments/            # вкладення до звітів
├── selenium-ide/
│   ├── sprint4-IT.side         # проєкт Selenium IDE 4 (TC-004)
│   └── export/                 # експорт Java JUnit (чернетка, Maven не збирає)
└── src/
    ├── main/java/ua/kpi/tzyapz/finkit/    # модуль v1 (не змінюється)
    └── test/java/ua/kpi/tzyapz/finkit/
        ├── ExampleTest.java               # зразок із пакета модуля
        ├── LoanCalculatorTest.java        # BL-10, BL-20, BL-30, BL-80
        ├── TransferValidatorTest.java     # BL-40, BL-50, BL-60
        ├── AccountLedgerTest.java         # BL-70, BL-75, BL-80
        └── ui/
            └── ParaBankUiTest.java        # WebDriver, @Tag("ui"): TC-004 … TC-028
```

## Автори тестів

Повний розподіл — у `docs/coverage-matrix.md`; авторство підтверджує історія комітів.

| Роль | ПІБ | Тести (рядки матриці) |
|---|---|---|
| Керівник тестування (КТ) | Курко Денис | — |
| Тест-аналітик (ТА) | Лук'яненко Арсеній | 1, 2, 3, 19, 20 |
| Інженер з тестування (ІТ) | Прудиус Олександр | 14, 15, 16; `ParaBankUiTest`; `sprint4-IT.side` |
| Скрам-майстер / рецензент (СМ) | Пузіков Костянтин | 7–10, 22 |
| Аудитор-опонент (АО) | Майоров Антон | 4, 5, 6, 11, 12, 13, 17, 18, 21, 23; рецензування (матриця, R1–R7) |
