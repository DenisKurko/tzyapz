# Досьє якості v4 · Спринт 4 · «ФінКит»

**Команда:** Team A · **Продукт:** П2 «ФінКит» · **Інкремент:** «Репозиторій автотестів + протокол запуску + звіти про дефекти модуля» · **Автор документа:** Майоров Антон (розділ керівника тестування — за перерозподілом задач) · **Дата:** 04.12.2026

**Джерела:** SRS «ФінКит» 1.1, розділ BL; тест-кейси спринта 3 (`docs/sprint3/test-cases.xlsx`); модуль бізнес-логіки v1 з пакета спринта (`code/modules/finkit/v1`, без змін); demo ParaBank https://parabank.parasoft.com/parabank/.

**Репозиторій:** https://github.com/DenisKurko/tzyapz, тека `docs/sprint4/` · **Трекер дефектів:** `docs/defect-drafts.md` (дефекти модуля MOD-xx і нові дефекти demo); дефекти demo спринта 3 — `docs/sprint3/bug-reports.md`.

## 1. Склад інкременту

| Файл | Зміст |
|---|---|
| `README.md` | цей документ: розділ «Автоматизація», збирання і запуск, автори тестів |
| `pom.xml`, `src/` | Maven-проєкт: модуль v1, юніт-тести JUnit 5, UI-тести Selenium WebDriver |
| `docs/coverage-matrix.md` | матриця «BL-вимога → правило → тест → автор → рецензент», рецензування R1–R7 |
| `docs/ui-scenarios.md` | тест-кейси спринта 3 → кроки, локатори, очікування, тест-метод |
| `docs/defect-drafts.md` | звіти MOD-01 … MOD-06, BUG-024 і повторне відтворення дефектів спринта 3 |
| `docs/surefire-summary.md` | протокол запуску: дата, команда, середовище, підсумок, червоні тести → звіти |
| `docs/attachments/` | вкладення до звітів |
| `selenium-ide/` | проєкт Selenium IDE (`sprint4-IT.side`) і експорт Java |
| `audit.md` | акт аудитора-опонента: відтворення «з нуля», простежуваність, DoD, питання замовника |
| `task-board.xlsx` | таблиця розподілу задач спринта |
| `retro.md` | протокол ретроспективи Start / Stop / Continue |

## 2. Автоматизація

### 2.1. Норматив: план і факт (команда з 5 осіб)

| Норматив | План | Факт | Стан |
|---|---|---|---|
| Юніт-тести JUnit 5 (параметризований метод = 1) | ≥ 20 | 23 | + |
| UI-сценарії WebDriver (тест-метод = тест-кейс спринта 3) | ≥ 8 | 10 | + |
| Знайдені дефекти модуля із 6 закладених (звіт + тест) | ≥ 5 | 6 | + |
| Юніт-тести на кожного члена команди (за комітами) | ≥ 3 | ТА 5 · СМ 5 · ІТ 3 · АО 10 · КТ 0 | частково: КТ — 0 |
| Сценарії Selenium IDE | 1–2 | 1 (TC-004) | + |

### 2.2. Покриття BL-вимог

| BL | Правило | Тестів | Червоні → звіт |
|---|---|---:|---|
| BL-10 | Ануїтетний платіж, HALF_UP | 1 | MOD-02 |
| BL-20 | Переплата A·n − P | 3 | MOD-02 |
| BL-30 | Межі P, n, r включно | 3 | MOD-01 |
| BL-40 | Сума, баланс, денний ліміт, однакові рахунки | 5 | MOD-05 |
| BL-50, BL-60 | Формат IBAN обох рахунків, лише формат | 2 | MOD-06 |
| BL-70 | Внесення, зняття, овердрафт | 6 | MOD-04 |
| BL-75 | Склад і порядок історії | 1 | MOD-03 |
| BL-80 | Реакція на null-аргументи | 2 | — |

Разом 23 тести; BL-вимог без тесту немає. Для правил з межами (BL-30, BL-40, BL-50, BL-70) перевірено значення на межі і поруч з обох боків, а також заборонений вхід. Розподіл за авторами, дані й межі кожного тесту — `docs/coverage-matrix.md`.

### 2.3. UI-сценарії

| Тест-кейс | Сценарій | Стан 10.12.2026 |
|---|---|---|
| TC-004 | Реєстрація нового клієнта | зелений |
| TC-005 | Реєстрація з порожнім «Прізвище» | червоний → BUG-016 |
| TC-013 | Вхід з коректними даними | зелений |
| TC-014 | Вхід з недійсним паролем | зелений (04.12 — червоний → BUG-001) |
| TC-016 | Огляд рахунків і рядок Total | зелений |
| TC-018 | Відкриття ощадного рахунку | зелений |
| TC-020 | Переказ між власними рахунками | зелений |
| TC-024 | Оплата рахунку (Bill Pay) | зелений (04.12 — червоний → BUG-002) |
| TC-026 | Пошук операцій за діапазоном дат | червоний → BUG-012 |
| TC-028 | Заявка на кредит 1000.00 / 200.00 | пропущено: передумова «≥ 200.00 на рахунку», demo дає 100.00 (04.12 — зелений; 01.12 — червоний → BUG-024) |

Сценарій Selenium IDE: TC-004, `selenium-ide/sprint4-IT.side` (Selenium IDE 4.1.0-beta.3), експорт Java — `selenium-ide/export/`.

### 2.4. Підсумок Surefire

`mvn clean test -DexcludedGroups=none`, 10.12.2026: **Tests run: 74, Failures: 12, Errors: 0, Skipped: 1**.
Юніт-тести — 64 запуски, 10 падінь (MOD-01 … MOD-06); UI-тести — 10 запусків, 2 падіння (дефекти demo спринта 3), 1 пропущено (TC-028).
04.12.2026 (74 / 15 / 0) проєкт відтворено «з нуля» за README (`audit.md`). Повний протокол — `docs/surefire-summary.md`.

### 2.5. Дефекти модуля v1

| ID | Вимога | Тест | Severity | Суть |
|---|---|---|---|---|
| MOD-01 | BL-30 | `LoanCalculatorTest.loanMethodsAcceptInclusiveBoundaries` | Major | строк n = 3 (нижня межа) відхиляється |
| MOD-02 | BL-10, BL-20 | `LoanCalculatorTest.monthlyPaymentCalculatesAndRoundsHalfUp` | Major | ставка округлюється до 4 знаків — платіж зміщено до 1,86 грн |
| MOD-03 | BL-75 | `AccountLedgerTest.historyPreservesOldestFirstOrderAndExcludesRejected` | Normal | історія від найновішої операції |
| MOD-04 | BL-70 | `AccountLedgerTest.withdrawWithinAndAtExactBalanceSucceeds` | Normal | зняття суми, що дорівнює балансу, відхиляється |
| MOD-05 | BL-40 | `TransferValidatorTest.validateAllowsValidAndBoundaryTransfers` | Normal | переказ рівно до ліміту 50 000 відхиляється |
| MOD-06 | BL-50 | `TransferValidatorTest.validateChecksBothIbansFormatOffline` | Major | IBAN одержувача не перевіряється |

Нові дефекти demo: BUG-024 (заявка на кредит → 500, нестабільний). Повторно відтворено дефекти спринта 3: BUG-012, BUG-016 (01.12, 04.12, 10.12); BUG-001, BUG-002 (04.12; 10.12 не відтворилися).

### 2.6. Висновок про стан модуля v1

Знайдено всі 6 закладених дефектів, по два в кожному класі модуля. Три з них Major: два впливають на суму кредиту
(MOD-01 — недоступний мінімальний строк, MOD-02 — розбіжність платежу з формулою SRS), один пропускає переказ на
недійсний рахунок (MOD-06). Модуль v1 правила розділу BL виконує не повністю і до випуску не готовий. Набір лишається
в репозиторії без змін: у спринті 5 він запускається на v2, і кожен червоний тест покаже, чи дефект виправлено
(closed), чи ні (reopened). Червоні UI-тести залежать від стану спільного demo, тому їхній набір може змінюватися
від прогону до прогону (див. `audit.md`, розділ 4).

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
червоними до виправлення у v2 (спринт 5). Інших падінь і `Errors` бути не повинно. UI-тест TC-028 пропускається (`Skipped`), якщо на рахунку нового клієнта demo менше 200.00.

| Червоний тест | Вимога | Звіт |
|---|---|---|
| `LoanCalculatorTest.loanMethodsAcceptInclusiveBoundaries` (3 набори з n = 3) | BL-30 | MOD-01 |
| `LoanCalculatorTest.monthlyPaymentCalculatesAndRoundsHalfUp` (2 набори) | BL-10 | MOD-02 |
| `LoanCalculatorTest.totalInterestMatchesTestPlanControlExample` | BL-20 | MOD-02 |
| `AccountLedgerTest.historyPreservesOldestFirstOrderAndExcludesRejected` | BL-75 | MOD-03 |
| `AccountLedgerTest.withdrawWithinAndAtExactBalanceSucceeds` | BL-70 | MOD-04 |
| `TransferValidatorTest.validateAllowsValidAndBoundaryTransfers` (набір 50 000.00) | BL-40 | MOD-05 |
| `TransferValidatorTest.validateChecksBothIbansFormatOffline` | BL-50 | MOD-06 |

UI-тести (`-DexcludedGroups=none`) працюють зі спільним demo ParaBank, стан якого змінюється між днями, тому набір червоних UI-тестів може відрізнятися від прогону до прогону. Кожен червоний UI-тест відповідає зареєстрованому дефекту demo:

| UI-тест | Тест-кейс | Звіт | Коли червоний |
|---|---|---|---|
| `ParaBankUiTest.emptyLastNameShowsErrorAndKeepsValues` | TC-005 (U-20) | BUG-016 (спринт 3) | 01.12, 04.12, 10.12 |
| `ParaBankUiTest.loginWithWrongPasswordShowsError` | TC-014 (F-20) | BUG-001 (спринт 3) | 04.12 |
| `ParaBankUiTest.payBillToNewPayee` | TC-024 (F-80) | BUG-002 (спринт 3) | 04.12 |
| `ParaBankUiTest.searchByDateRange` | TC-026 (F-90) | BUG-012 (спринт 3) | 01.12, 04.12, 10.12 |
| `ParaBankUiTest.loanRequestWithTwentyPercentDownPaymentIsApproved` | TC-028 (F-110) | BUG-024 | 01.12 (10.12 — пропущено) |

Звіти про дефекти модуля і нові дефекти demo: `docs/defect-drafts.md`; вкладення — `docs/attachments/`.

## Звіти Surefire

Після запуску звіти лежать у `target/surefire-reports/`:

- `*.txt` — підсумок по класу і трасування падінь;
- `TEST-*.xml` — кожен запуск з назвою `@DisplayName` і часом.

Тека `target/` не комітиться (`.gitignore`). Протокол підсумкового прогону — `docs/surefire-summary.md`.

## Структура

```
sprint4/
├── README.md                   # досьє якості v4: автоматизація, збирання, запуск, автори
├── audit.md                    # акт аудитора-опонента
├── retro.md                    # протокол ретроспективи
├── task-board.xlsx             # таблиця розподілу задач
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
