# Звіти про дефекти модуля `finkit` v1.0.0

Отримані прогоном `mvn -B test`, JDK 17.0.21.1, Maven 3.9.16.

---

## MOD-01 — Нижня межа строку кредиту 3 місяці відхиляється

**Severity:** Major · **Priority:** P3 · **Status:** New
**Linked:** тест `LoanCalculatorTest.loanMethodsAcceptInclusiveBoundaries`; вимога BL-30 (до 10.12 — також `totalInterestSubtractsPrincipalExactly`; після R3 його дані не зачіпають межу n = 3)

### Description
BL-30: обидва методи `LoanCalculator` приймають `n` у межах 3..60 місяців **включно**. У коді
перевірка `months <= MIN_MONTHS` відхиляє значення 3, тому клієнт не може оформити кредит на
мінімальний дозволений строк. Межа 60 працює правильно, значення 2 і 61 відхиляються правильно.
Severity Major: частина дозволеного діапазону недоступна, але інші строки працюють.
Priority P3: інших тестів не блокує.

### Steps to reproduce
1. `mvn test -Dtest=LoanCalculatorTest#loanMethodsAcceptInclusiveBoundaries`
2. Або вручну: `new LoanCalculator().monthlyPayment(new BigDecimal("1000.00"), new BigDecimal("5"), 3)`

### Actual result
`IllegalArgumentException: Строк має бути в межах 3..60 місяців`

### Expected result
Платіж обчислено без винятку (BL-30, межа включно)

### Environment
модуль `ua.kpi.tzyapz.finkit` v1.0.0; JDK 17.0.21.1; Maven 3.9.16; Windows 11 / WSL1 Ubuntu 26.04

---

## MOD-02 — Щомісячний платіж і переплата розходяться з формулою SRS

**Severity:** Major · **Priority:** P3 · **Status:** New
**Linked:** тести `LoanCalculatorTest.monthlyPaymentCalculatesAndRoundsHalfUp`, `LoanCalculatorTest.totalInterestMatchesTestPlanControlExample`; вимоги BL-10, BL-20

### Description
BL-10 задає A = P·i / (1 − (1 + i)^(−n)), i = r/12/100, без проміжного округлення. Код рахує через
`double` і попередньо округлює місячну ставку до 4 знаків (`divide(BigDecimal.valueOf(1200), 4, HALF_UP)`),
тому на ставках, не кратних 12, платіж зміщений на 0,91–1,86 грн: 100 000 грн під 10 % на 12 місяців
дає 8789.73 замість 8791.59; 50 000 під 7 % на 24 місяці — 2237.72 замість 2238.63.
Те саме зміщення переноситься в переплату (BL-20), бо вона рахується від округленого платежу: контрольний приклад плану тестування (100 000 грн, 20 %, 12 місяців) дає 11184.44 замість 11161.40.
Severity Major: сума платежу в договорі розходиться зі специфікацією; на ставках, кратних 12, збігається.
Priority P3: інших тестів не блокує.

### Steps to reproduce
1. `mvn test -Dtest=LoanCalculatorTest#monthlyPaymentCalculatesAndRoundsHalfUp+totalInterestMatchesTestPlanControlExample`
2. Вручну: `new LoanCalculator().monthlyPayment(new BigDecimal("100000.00"), new BigDecimal("10"), 12)`
3. Вручну: `new LoanCalculator().totalInterest(new BigDecimal("100000.00"), new BigDecimal("20"), 12)`

### Actual result
`8789.73` (крок 2); `11184.44` (крок 3)

### Expected result
`8791.59` (крок 2; формула BL-10, HALF_UP, scale 2); `11161.40` (крок 3; BL-20 від A = 9263.45)

### Environment
модуль `ua.kpi.tzyapz.finkit` v1.0.0; JDK 17.0.21.1; Maven 3.9.16

---

## MOD-03 — Історія операцій повертається від найновішої до найстарішої

**Severity:** Normal · **Priority:** P3 · **Status:** New
**Linked:** тест `AccountLedgerTest.historyPreservesOldestFirstOrderAndExcludesRejected`; вимога BL-75

### Description
BL-75: `history()` повертає операції в порядку виконання, першою — найстаріша. У коді після копіювання
списку викликається `Collections.reverse`, тому першим іде останній запис. Склад, суми й `balanceAfter`
правильні, відхилені операції в історію не потрапляють — порушено лише порядок.
Severity Normal: дані коректні, змінено порядок викладу, але виписка за рахунком читається у зворотному порядку.
Priority P3: інших тестів не блокує.

### Steps to reproduce
1. `mvn test -Dtest=AccountLedgerTest#historyPreservesOldestFirstOrderAndExcludesRejected`
2. Вручну: `deposit(100.00)`, `withdraw(40.25)`, потім `history().get(0).type()`

### Actual result
`WITHDRAWAL` (першим повертається останній запис)

### Expected result
`DEPOSIT` (BL-75: першою — найстаріша операція)

### Environment
модуль `ua.kpi.tzyapz.finkit` v1.0.0; JDK 17.0.21.1; Maven 3.9.16

---

## MOD-04 — Зняття суми, що дорівнює балансу, відхиляється як овердрафт

**Severity:** Normal · **Priority:** P3 · **Status:** New
**Linked:** тест `AccountLedgerTest.withdrawWithinAndAtExactBalanceSucceeds`; вимога BL-70
**Reporter:** Прудиус О. (ІТ); доповнено за шаблоном — Майоров А. (АО)

### Description
BL-70: `withdraw(amount)` зменшує баланс; овердрафт заборонено, тобто зняття дозволене при amount ≤ balance.
У коді перевірка `value.compareTo(balance) >= 0` відхиляє і випадок amount = balance, тому клієнт не може
зняти всі кошти з рахунку. Зняття суми, меншої за баланс, і відмова при amount > balance працюють правильно.
Severity Normal: межове значення недоступне, решта операцій працює.
Priority P3: інших тестів не блокує.

### Steps to reproduce
1. `mvn test -Dtest='AccountLedgerTest#withdrawWithinAndAtExactBalanceSucceeds'`
2. Вручну: `deposit(100.00)`, `withdraw(40.25)`, `withdraw(59.75)`

### Actual result
`IllegalStateException: Овердрафт заборонено: недостатньо коштів` на кроці `withdraw(59.75)`; баланс лишається 59.75

### Expected result
Зняття виконано, `balance()` = `0.00` (BL-70, amount ≤ balance)

### Environment
модуль `ua.kpi.tzyapz.finkit` v1.0.0; JDK 25.0.5.103, Windows 11 (перше виявлення); JDK 17, Linux (повторний прогін); Maven 3.9

---

## MOD-05 — Переказ рівно до денного ліміту 50 000 грн відхиляється

**Severity:** Normal · **Priority:** P3 · **Status:** New
**Linked:** тест `TransferValidatorTest.validateAllowsValidAndBoundaryTransfers` (набір 5); вимога BL-40

### Description
BL-40: переказ дозволено, якщо todaySpent + amount ≤ 50 000 грн (межа включно). У коді
`todaySpent.add(amount).compareTo(DAILY_LIMIT) >= 0` додає DAILY_LIMIT_EXCEEDED і тоді, коли сума дорівнює
рівно 50 000.00. Значення 49 999.99 дозволяється, 50 000.01 відхиляється — обидва правильно.
Severity Normal: клієнт не може використати ліміт повністю, інші перекази працюють.
Priority P3: інших тестів не блокує.

### Steps to reproduce
1. `mvn test -Dtest='TransferValidatorTest#validateAllowsValidAndBoundaryTransfers'`
2. Вручну: `validate("UA213223130000026007233566001", "UA903052992990004149123456789", 10000.00, 60000.00, 40000.00)`

### Actual result
`[DAILY_LIMIT_EXCEEDED]`

### Expected result
`[]` — порожній перелік, переказ дозволено (40 000.00 + 10 000.00 = 50 000.00 ≤ 50 000)

### Environment
модуль `ua.kpi.tzyapz.finkit` v1.0.0; JDK 17; Maven 3.9; Linux

---

## MOD-06 — IBAN рахунку-одержувача не перевіряється

**Severity:** Major · **Priority:** P3 · **Status:** New
**Linked:** тест `TransferValidatorTest.validateChecksBothIbansFormatOffline`; вимога BL-50

### Description
BL-50: IBAN рахунку-джерела **та рахунку-одержувача** має відповідати українському формату («UA» + 27 цифр);
інакше — INVALID_FROM_IBAN або INVALID_TO_IBAN. `validate` перевіряє лише `fromIban`; код INVALID_TO_IBAN
не додається ніколи, тож переказ на рядок довільного вигляду вважається дозволеним.
`isValidIban` сам по собі працює правильно.
Severity Major: валідація пропускає переказ на недійсний рахунок — гроші можуть піти в нікуди.
Priority P3: інших тестів не блокує.

### Steps to reproduce
1. `mvn test -Dtest='TransferValidatorTest#validateChecksBothIbansFormatOffline'`
2. Вручну: `validate("UA213223130000026007233566001", "UA123", 100.00, 5000.00, 0.00)`

### Actual result
`[]` — переказ дозволено

### Expected result
`[INVALID_TO_IBAN]` (BL-50)

### Environment
модуль `ua.kpi.tzyapz.finkit` v1.0.0; JDK 17; Maven 3.9; Linux

---

# Дефекти demo ParaBank, виявлені UI-тестами спринта 4

Нумерація продовжує трекер спринта 3 (`docs/sprint3/bug-reports.md`, BUG-001 … BUG-023).
Червоні UI-тести з уже зареєстрованими дефектами спринта 3 — див. «Повторне відтворення» в кінці розділу.

## BUG-024 — Заявка на кредит завершується внутрішньою помилкою сервера (500)

**Severity:** Major · **Priority:** P2 · **Status:** New
**Linked:** тест `ParaBankUiTest.loanRequestWithTwentyPercentDownPaymentIsApproved` (TC-028); вимога F-110

### Description
F-110: клієнт подає заявку на кредит і отримує рішення (Approved / Denied) та, у разі схвалення, номер
нового кредитного рахунку. 01.12.2026 будь-яка заявка на Request Loan завершується сторінкою
«Error! An internal error has occurred and has been logged.»; запит `POST …/services_proxy/bank/requestLoan`
повертає `500 Internal Server Error`. Рішення не виводиться, новий рахунок не створюється.
Відтворено автотестом і вручну; результат однаковий для внеску 200.00 і 0.00, тобто не залежить від даних форми.
09.11.2026 (спринт 3, Run 1) та сама заявка давала Status: Approved.
Severity Major: функція заявки на кредит недоступна повністю; решта кабінету працює.
Priority P2: блокує TC-028 і юзабіліті-кейс TC-041 (подання заявки на кредит).

**Відтворюваність: нестабільна.** 01.12.2026 — відтворено автотестом і вручну (внесок 200.00 і 0.00).
04.12.2026 — TC-028 пройшов: заявку 1000.00 / 200.00 схвалено (стартовий баланс demo цього дня знову 515.50).
10.12.2026 — TC-028 пропущено: стартовий баланс demo 100.00, внесок 200.00 неможливий.
Умову прояву встановити не вдалося: стан спільного demo змінюється між днями, а Admin Page змінювати заборонено (п. 5.4).

### Steps to reproduce
1. Зареєструвати нового клієнта на https://parabank.parasoft.com/parabank/register.htm (латиниця, логін ≤ 20 символів)
2. Accounts Overview — запам'ятати рахунок А, створений при реєстрації
3. Request Loan: Loan Amount `1000.00`, Down Payment `200.00`, From account — рахунок А
4. Apply Now
5. Повторити кроки 3–4 з Down Payment `0.00`

Автотест: `mvn test -DexcludedGroups=none -Dtest='ParaBankUiTest#loanRequestWithTwentyPercentDownPaymentIsApproved'`

### Actual result
Після кроків 4 і 5: «Error! An internal error has occurred and has been logged.»; у DevTools запит
`requestLoan?customerId=34190&amount=1000&downPayment=200&fromAccountId=45756` — `500 Internal Server Error`
(01.12.2026, 20:11:52 GMT). Автотест: `Замість рішення demo показало помилку: Error!`

### Expected result
«Loan Request Processed», Status: Approved і номер нового кредитного рахунку (F-110; кейс TC-028)

### Environment
https://parabank.parasoft.com/parabank/, стан на 01.12.2026; Chrome for Testing 158.0.8127.88 (автотест, Selenium Manager); Brave Origin 1.100.59, Chromium 158.0.8127.92 (ручне відтворення, DevTools); Linux (CachyOS)

### Attachments
- `docs/attachments/BUG-024-1.png` — сторінка після Apply Now
- `docs/attachments/BUG-024-2.png` — DevTools, Network: `requestLoan` → 500

## Повторне відтворення дефектів спринта 3 UI-тестами

Звіти — у `docs/sprint3/bug-reports.md`; тут — лише нові факти відтворення.

| Звіт | UI-тест (кейс) | Дата | Що показав тест |
|---|---|---|---|
| BUG-001 | `loginWithWrongPasswordShowsError` (TC-014) | 04.12.2026 | Логін нового клієнта, пароль `wrong_pass123` → `overview.htm`, «Welcome John Smith» (вхід у чужий кабінет). 01.12.2026 і 10.12.2026 — не відтворювався (тест зелений) |
| BUG-002 | `payBillToNewPayee` (TC-024) | 04.12.2026 | «Bill Payment … in the amount of $50.00 … was successful», баланс рахунку лишився 515.50 замість 465.50. Підтверджено вручну: рахунок 41982, $515.50 до і після оплати. 01.12.2026 і 10.12.2026 — не відтворювався |
| BUG-012 | `searchByDateRange` (TC-026) | 01.12, 04.12, 10.12.2026 | «Invalid date format» на ДД.ММ.РРРР |
| BUG-016 | `emptyLastNameShowsErrorAndKeepsValues` (TC-005) | 01.12, 04.12, 10.12.2026 | Password і Confirm очищаються після помилки валідації |

BUG-001 і BUG-002 у спринті 3 мали статус «нестабільний» і відтворювались лише 09.11.2026; автотест відтворив обидва, отже дефекти лишаються актуальними для повторної перевірки в спринті 5.

