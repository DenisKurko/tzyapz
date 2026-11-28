# Звіти про дефекти модуля `finkit` v1.0.0

Отримані прогоном `mvn -B test`, JDK 17.0.21.1, Maven 3.9.16.

---

## MOD-01 — Нижня межа строку кредиту 3 місяці відхиляється

**Severity:** Major · **Priority:** P3 · **Status:** New
**Linked:** тест `LoanCalculatorTest.loanMethodsAcceptInclusiveBoundaries`; вимога BL-30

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
