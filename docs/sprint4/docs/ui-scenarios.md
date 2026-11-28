# UI-сценарії для автоматизації · Спринт 4 · «ФінКит»

Джерело: тест-кейси спринта 3. Локатори взяті з HTML demo-застосунку ParaBank (стан 24.11.2026): `id` і `name`
реальних елементів. Кожен тест має тег `@Tag("ui")`, сам відкриває й закриває браузер, очікування — через
`WebDriverWait` на стан елемента.

| TC | Сценарій | Кроки | Локатори | Очікування | Тест-метод |
|---|---|---|---|---|---|
| TC-004 | Реєстрація нового клієнта | 1. Відкрити `index.htm` 2. «Register» 3. Заповнити 11 полів 4. «Register» | `#customerForm`; `#customer\.firstName`, `#customer\.lastName`, `#customer\.address\.street`, `#customer\.address\.city`, `#customer\.address\.state`, `#customer\.address\.zipCode`, `#customer\.phoneNumber`, `#customer\.ssn`, `#customer\.username`, `#customer\.password`, `#repeatedPassword`; `input[value="Register"]` | «Your account was created successfully»; у меню є «Log Out» | `RegistrationTest.registerNewCustomer` |
| TC-005 | Реєстрація без обов'язкового поля | 1. `index.htm` → «Register» 2. Заповнити все, крім логіна 3. «Register» | ті самі поля | Форма не відправлена, адреса лишається `register.htm`, біля поля логіна повідомлення про обов'язковість | `RegistrationValidationTest.emptyUsernameStaysOnForm` |
| TC-013 | Вхід з коректними даними | 1. Головна 2. Логін і пароль 3. «Log In» | `input[name="username"]`, `input[name="password"]`, `input[value="Log In"]`, `#loginPanel` | «Welcome …» і «Log Out» у лівому меню; відкривається огляд рахунків | `LoginTest.loginWithValidCredentials` |
| TC-014 | Вхід з неправильним паролем | 1. Головна 2. Логін і хибний пароль 3. «Log In» | ті самі | «The username and password could not be verified.»; меню кабінету не з'являється | `LoginTest.loginWithWrongPasswordShowsError` |
| TC-016 | Огляд рахунків після входу | 1. Увійти 2. Пункт «Accounts Overview» | `#accountTable`, `#showOverview`, посилання меню на `overview.htm` | Таблиця з рахунками, у кожному рядку баланс і доступна сума; під таблицею «Total» | `OverviewTest.showsAccountsTableWithTotal` |
| TC-018 | Відкриття ощадного рахунку | 1. Увійти 2. «Open New Account» 3. Тип `SAVINGS`, рахунок-джерело 4. «Open New Account» | `#type` (select), `#fromAccountId` (select), `input[value="Open New Account"]`, `#openAccountResult`, `#newAccountId` | «Account Opened!» і номер нового рахунку | `OpenAccountTest.openSavingsAccount` |
| TC-020 | Переказ між власними рахунками | 1. Увійти 2. «Transfer Funds» 3. Сума 100.00, джерело й одержувач 4. «Transfer» | `#amount`, `#fromAccountId` (select), `#toAccountId` (select), `input[value="Transfer"]` | «Transfer Complete!» із сумою 100.00; баланси в огляді змінені на 100.00 | `TransferTest.transferBetweenOwnAccounts` |
| TC-024 | Оплата рахунку одержувачу | 1. Увійти 2. «Bill Pay» 3. Реквізити, рахунок, сума 4. «Send Payment» | `#payee\.name`, `#payee\.address\.street`, `#payee\.address\.city`, `#payee\.address\.state`, `#payee\.address\.zipCode`, `#payee\.phoneNumber`, `#payee\.accountNumber`, `#verifyAccount`, `#amount`, `#fromAccountId` (select), `input[value="Send Payment"]` | «Bill Payment Complete» із сумою; сума списана з обраного рахунку | `BillPayTest.payBillToNewPayee` |
| TC-026 | Пошук операцій за сумою | 1. Увійти 2. «Find Transactions» 3. Сума 4. Кнопка пошуку за сумою | `#accountId` (select), `#amount`, `#findByAmount`, `#transactionBody` | У результатах операція із заданою сумою; для відсутньої суми — «No transactions found» | `FindTransactionsTest.searchByAmount` |
| TC-028 | Заявка на кредит | 1. Увійти 2. «Request Loan» 3. Сума 50000, внесок 10000, рахунок 4. «Apply Now» | `#amount`, `#downPayment`, `#fromAccountId` (select), `input[value="Apply Now"]`, `#requestLoanResult`, `#loanStatus` | «Loan Request Processed», статус «Approved» або «Denied» із поясненням | `LoanRequestTest.applicationGetsDecision` |

`#fromAccountId`, `#toAccountId`, `#type`, `#accountId` — елементи `<select>`, тому в коді `new Select(...)`.
Номери рахунків після скидання даних demo змінюються: брати перший `option`, а не фіксований номер.
