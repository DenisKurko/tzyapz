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

Усі команди виконуються з теки `sprint4/`, де лежить `pom.xml`:

```bash
git clone <url-репозиторію>
cd <репозиторій>/sprint4
mvn clean test                                   # усі юніт-тести (тег ui виключено в pom.xml)
mvn test -Dtest=LoanCalculatorTest               # один клас
mvn test -Dtest='LoanCalculatorTest#monthlyPaymentOutOfBoundsThrows'   # один метод
mvn test -DexcludedGroups=none                   # юніт- і UI-тести разом
```

## Очікуваний результат на модулі v1

`BUILD FAILURE` — це очікуваний результат: у модулі є закладені дефекти, і тести, що їх фіксують, лишаються
червоними до виправлення у v2 (спринт 5). Інших падінь і `Errors` бути не повинно.

| Червоний тест | Вимога | Звіт |
|---|---|---|
| `LoanCalculatorTest.loanMethodsAcceptInclusiveBoundaries` (3 набори з n = 3) | BL-30 | MOD-01 |
| `LoanCalculatorTest.monthlyPaymentCalculatesAndRoundsHalfUp` (2 набори) | BL-10 | MOD-02 |
| `LoanCalculatorTest.totalInterestMatchesTestPlanControlExample` | BL-20 | MOD-02 |
| `AccountLedgerTest.historyPreservesOldestFirstOrderAndExcludesRejected` | BL-75 | MOD-03 |

Звіти про дефекти: `docs/defect-drafts.md`.

## Звіти Surefire

Після запуску звіти лежать у `target/surefire-reports/`:

- `*.txt` — підсумок по класу і трасування падінь;
- `TEST-*.xml` — кожен запуск з назвою `@DisplayName` і часом.

Тека `target/` не комітиться (`.gitignore`).

## Структура

```
sprint4/
├── README.md
├── .gitignore
├── pom.xml                     # JDK 17, JUnit 5.10.2, Selenium 4.21.0, Surefire 3.2.5
├── docs/
│   ├── coverage-matrix.md      # BL-вимога → правило → тест → автор → рецензент
│   ├── ui-scenarios.md         # TC спринта 3 → кроки, локатори, очікування
│   └── defect-drafts.md        # звіти про дефекти модуля MOD-xx
└── src/
    ├── main/java/ua/kpi/tzyapz/finkit/    # модуль v1 (не змінюється)
    └── test/java/ua/kpi/tzyapz/finkit/
        ├── ExampleTest.java               # зразок із пакета модуля
        ├── LoanCalculatorTest.java
        └── AccountLedgerTest.java
```

## Автори тестів

Повний розподіл — у `docs/coverage-matrix.md`; авторство підтверджує історія комітів.

| Роль | ПІБ | Тести (рядки матриці) |
|---|---|---|
| Керівник тестування (КТ) | `<ПІБ>` | 11, 12, 13 |
| Тест-аналітик (ТА) | Лук'яненко Арсеній | 1, 2, 3, 19, 20 |
| Інженер з тестування (ІТ) | `<ПІБ>` | 14, 15, 16, 21, 24 |
| Скрам-майстер / рецензент (СМ) | `<ПІБ>` | 7, 8, 9, 10, 22 |
| Аудитор-опонент (АО) | Майоров Антон | 4, 5, 6, 17, 18, 23 |
