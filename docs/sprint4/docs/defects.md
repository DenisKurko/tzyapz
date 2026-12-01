## BUG-001 - Неможливо зняти точний баланс рахунку
Severity: Normal
Priority: P3
### Description
При спробі зняти суму рівну тій, що є на рахунку, модуль книги обліку не дає цього зробити.
Severity: Normal - Списання суми, що залишає хоч одну копійку на балансі працює.
Priority: P3 - інших тестів не блокує.
### Steps to reproduce 
1. mvn test -Dtest=withdrawWithinAndAtExactBalanceSucceeds
### Actual result
java.lang.IllegalStateException: Овердрафт заборонено: недостатньо коштів
### Expected result
Списання обчислено без вийнятку, на рахунку залишається 0.00 гривень
### Enviroment
модуль ua.kpi.tzyapz.finkit v1.0.0; JDK 25.0.5.103; Maven 3.9.16; Windows 11