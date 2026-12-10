package ua.kpi.tzyapz.finkit.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * UI-тести Selenium WebDriver для demo-застосунку ParaBank за тест-кейсами спринта 3
 * (TC-004, TC-005, TC-013, TC-014, TC-016, TC-018, TC-020, TC-024, TC-026, TC-028).
 * Автор: Прудиус Олександр (ІТ); TC-005, TC-014, TC-020, TC-026, TC-028 узгоджено з кейсами спринта 3 — Майоров Антон (АО).
 * <p>
 * Запуск: {@code mvn test -DexcludedGroups=none -Dtest=ParaBankUiTest}
 * За замовчуванням браузер headless; показати вікно (демо): {@code -Dheadless=false}.
 */
@Tag("ui")
@DisplayName("ФінКит — UI-тести ParaBank (Selenium WebDriver)")
class ParaBankUiTest {

    private static final String BASE_URL = System.getProperty(
            "parabank.url", "https://parabank.parasoft.com/parabank/");
    private static final Duration TIMEOUT = Duration.ofSeconds(15);

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1280,900");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, TIMEOUT);
        // Під час переходу сторінки demo перемальовує панелі: застарілий елемент — не результат перевірки (R9)
        wait.ignoring(StaleElementReferenceException.class);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("TC-004: реєстрація нового клієнта")
    void registerNewCustomer() {
        String username = uniqueUsername();
        String password = "Password123!";

        openIndex();
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Register"))).click();
        fillRegistrationForm(username, password);
        driver.findElement(By.cssSelector("input[value='Register']")).click();

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.id("rightPanel"), "Your account was created successfully"));
        WebElement logOutLink = wait.until(ExpectedConditions.visibilityOfElementLocated(By.linkText("Log Out")));

        assertTrue(driver.findElement(By.id("rightPanel")).getText().contains("Your account was created successfully"));
        assertTrue(logOutLink.isDisplayed());
    }

    @Test
    @DisplayName("TC-005: реєстрація з порожнім «Прізвище» — повідомлення поряд із полем, інші значення збережено")
    void emptyLastNameShowsErrorAndKeepsValues() {
        // arrange: усі поля заповнено, «Прізвище» порожнє
        String username = uniqueUsername();
        String password = "Password123!";
        openIndex();
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Register"))).click();
        fillRegistrationForm(username, password);
        driver.findElement(By.id("customer.lastName")).clear();

        // act
        driver.findElement(By.cssSelector("input[value='Register']")).click();

        // assert — на demo Password і Confirm очищаються: BUG-016 (U-20)
        WebElement lastNameError = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("customer.lastName.errors")));
        assertAll("TC-005",
                () -> assertTrue(lastNameError.getText().contains("Last name is required"),
                        "Повідомлення біля «Прізвище»: " + lastNameError.getText()),
                () -> assertTrue(driver.findElements(By.linkText("Log Out")).isEmpty(),
                        "Реєстрація не має виконатися"),
                () -> assertEquals("Galychanyn",
                        driver.findElement(By.id("customer.firstName")).getAttribute("value"),
                        "U-20: значення «Ім'я» збережено"),
                () -> assertEquals(username,
                        driver.findElement(By.id("customer.username")).getAttribute("value"),
                        "U-20: значення «Логін» збережено"),
                () -> assertEquals(password,
                        driver.findElement(By.id("customer.password")).getAttribute("value"),
                        "U-20: значення Password збережено"),
                () -> assertEquals(password,
                        driver.findElement(By.id("repeatedPassword")).getAttribute("value"),
                        "U-20: значення Confirm збережено")
        );
    }

    @Test
    @DisplayName("TC-013: вхід з коректними даними")
    void loginWithValidCredentials() {
        Credentials creds = registerFreshUserAndLogOut();

        openIndex();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginPanel")));
        driver.findElement(By.cssSelector("input[name='username']")).sendKeys(creds.username());
        driver.findElement(By.cssSelector("input[name='password']")).sendKeys(creds.password());
        driver.findElement(By.cssSelector("input[value='Log In']")).click();

        // спершу чекаємо сторінку кабінету, потім шукаємо панель: #leftPanel є і на сторінці входу (R9)
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.linkText("Log Out")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("accountTable")));
        WebElement leftPanel = driver.findElement(By.id("leftPanel"));

        assertTrue(leftPanel.getText().contains("Welcome"),
                "У лівому меню має бути привітання 'Welcome'");
        assertTrue(driver.findElement(By.linkText("Log Out")).isDisplayed());
        assertTrue(driver.getCurrentUrl().contains("overview.htm"),
                "Після входу має відкритися огляд рахунків");
    }

    @Test
    @DisplayName("TC-014: вхід з недійсним паролем — «could not be verified», вхід не виконано")
    void loginWithWrongPasswordShowsError() {
        // arrange
        Credentials creds = registerFreshUserAndLogOut();
        openIndex();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginPanel")));
        driver.findElement(By.cssSelector("input[name='username']")).sendKeys(creds.username());
        driver.findElement(By.cssSelector("input[name='password']")).sendKeys("wrong_pass123");

        // act
        driver.findElement(By.cssSelector("input[value='Log In']")).click();

        // assert — чекаємо будь-яку відповідь: повідомлення про помилку або вхід у кабінет.
        // 04.12.2026 червоний: вхід у кабінет «John Smith» — BUG-001 (спринт 3); 19.11.2026 — внутрішня помилка, BUG-021
        wait.until(d -> d.findElement(By.id("rightPanel")).getText().contains("Error")
                || !d.findElements(By.linkText("Log Out")).isEmpty());
        String panel = driver.findElement(By.id("rightPanel")).getText();
        String leftPanel = driver.findElement(By.id("leftPanel")).getText();
        assertAll("TC-014",
                () -> assertTrue(panel.contains("The username and password could not be verified."),
                        "Очікуване повідомлення F-20, фактично: " + panel),
                () -> assertTrue(driver.findElements(By.linkText("Log Out")).isEmpty(),
                        "Вхід із хибним паролем виконано: " + leftPanel + " | " + driver.getCurrentUrl())
        );
    }

    @Test
    @DisplayName("TC-016: огляд рахунків після входу показує таблицю та Total")
    void showsAccountsTableWithTotal() {
        registerFreshUser();

        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href*='overview.htm']"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("showOverview")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("accountTable")));
        wait.until(d -> d.findElements(By.cssSelector("#accountTable tbody tr")).size() >= 2);

        List<WebElement> rows = driver.findElements(By.cssSelector("#accountTable tbody tr"));
        assertTrue(rows.size() >= 2, "Таблиця повинна містити щонайменше один рахунок і рядок Total");

        boolean hasAccountRow = false;
        boolean hasTotalRow = false;
        for (WebElement row : rows) {
            String rowText = row.getText();
            if (rowText.contains("Total")) {
                hasTotalRow = true;
            } else {
                List<WebElement> cells = row.findElements(By.tagName("td"));
                if (cells.size() == 3) {
                    hasAccountRow = true;
                    assertFalse(cells.get(0).getText().isBlank(), "Номер рахунку не має бути порожнім");
                    assertFalse(cells.get(1).getText().isBlank(), "Баланс не має бути порожнім");
                    assertFalse(cells.get(2).getText().isBlank(), "Доступна сума не має бути порожньою");
                }
            }
        }

        assertTrue(hasAccountRow, "У таблиці має бути щонайменше один рядок рахунку");
        assertTrue(hasTotalRow, "Під таблицею має відображатися рядок Total");
    }

    @Test
    @DisplayName("TC-018: відкриття ощадного рахунку (SAVINGS)")
    void openSavingsAccount() {
        registerFreshUser();

        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Open New Account"))).click();

        Select typeSelect = waitForSelectOptions(By.id("type"), 2);
        typeSelect.selectByVisibleText("SAVINGS");

        Select fromAccountSelect = waitForSelectOptions(By.id("fromAccountId"), 1);
        fromAccountSelect.selectByIndex(0);

        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("input[value='Open New Account']"))).click();

        WebElement result = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("openAccountResult")));
        WebElement newAccountId = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("newAccountId")));

        assertTrue(result.getText().contains("Account Opened!"),
                "Очікували повідомлення 'Account Opened!', отримали: " + result.getText());
        assertFalse(newAccountId.getText().isBlank(), "Має відображатися номер нового рахунку");
    }

    @Test
    @DisplayName("TC-020: переказ 100.00 між власними рахунками — баланси змінено на 100.00")
    void transferBetweenOwnAccounts() {
        // arrange: другий рахунок; джерело — рахунок, на якому є щонайменше 100.00
        registerFreshUser();
        openSecondSavingsAccount();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href*='overview.htm']"))).click();
        Map<String, BigDecimal> balancesBefore = readAccountBalances();
        BigDecimal transferAmount = new BigDecimal("100.00");
        String fromAccountId = balancesBefore.entrySet().stream()
                .filter(e -> e.getValue().compareTo(transferAmount) >= 0)
                .map(Map.Entry::getKey).findFirst()
                .orElseThrow(() -> new AssertionError("Передумова: немає рахунку з балансом ≥ 100.00: " + balancesBefore));
        String toAccountId = balancesBefore.keySet().stream()
                .filter(id -> !id.equals(fromAccountId)).findFirst()
                .orElseThrow(() -> new AssertionError("Передумова: потрібно 2 рахунки: " + balancesBefore));

        // act
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Transfer Funds"))).click();
        WebElement amountInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("amount")));
        waitForSelectOptions(By.id("fromAccountId"), 2).selectByVisibleText(fromAccountId);
        waitForSelectOptions(By.id("toAccountId"), 2).selectByVisibleText(toAccountId);
        amountInput.clear();
        amountInput.sendKeys("100.00");
        driver.findElement(By.cssSelector("input[value='Transfer']")).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("rightPanel"), "Transfer Complete!"));
        String confirmation = driver.findElement(By.id("rightPanel")).getText();

        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href*='overview.htm']"))).click();
        Map<String, BigDecimal> balancesAfter = readAccountBalances();

        // assert
        assertAll("TC-020",
                () -> assertTrue(confirmation.contains("100.00"), "Підтвердження із сумою: " + confirmation),
                () -> assertEquals(balancesBefore.get(fromAccountId).subtract(transferAmount),
                        balancesAfter.get(fromAccountId), "Баланс джерела зменшено на 100.00"),
                () -> assertEquals(balancesBefore.get(toAccountId).add(transferAmount),
                        balancesAfter.get(toAccountId), "Баланс одержувача збільшено на 100.00")
        );
    }

    @Test
    @DisplayName("TC-024: оплата рахунку новому одержувачу (Bill Pay)")
    void payBillToNewPayee() {
        registerFreshUser();

        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href*='overview.htm']"))).click();
        Map<String, BigDecimal> balancesBefore = readAccountBalances();
        String sourceAccountId = balancesBefore.keySet().iterator().next();
        BigDecimal balanceBefore = balancesBefore.get(sourceAccountId);
        BigDecimal paymentAmount = new BigDecimal("50.00");

        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Bill Pay"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(byIdOrName("payee.name"))).sendKeys("Kyivenergo");
        driver.findElement(byIdOrName("payee.address.street")).sendKeys("Khreshchatyk 1");
        driver.findElement(byIdOrName("payee.address.city")).sendKeys("Kyiv");
        driver.findElement(byIdOrName("payee.address.state")).sendKeys("Kyiv");
        driver.findElement(byIdOrName("payee.address.zipCode")).sendKeys("01001");
        driver.findElement(byIdOrName("payee.phoneNumber")).sendKeys("0001234567");
        driver.findElement(byIdOrName("payee.accountNumber")).sendKeys("007654321");
        driver.findElement(byIdOrName("verifyAccount")).sendKeys("007654321");
        driver.findElement(byIdOrName("amount")).sendKeys("50.00");

        Select fromAccountSelect = waitForSelectOptions(byIdOrName("fromAccountId"), 1);
        fromAccountSelect.selectByVisibleText(sourceAccountId);

        driver.findElement(By.cssSelector("input[value='Send Payment']")).click();

        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("rightPanel"), "Bill Payment Complete"));
        WebElement rightPanel = driver.findElement(By.id("rightPanel"));
        assertTrue(rightPanel.getText().contains("Bill Payment Complete"));
        assertTrue(rightPanel.getText().contains("50.00"));

        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href*='overview.htm']"))).click();
        Map<String, BigDecimal> balancesAfter = readAccountBalances();

        // 04.12.2026 червоний: оплату підтверджено, сума не списана — BUG-002 (спринт 3)
        assertEquals(
                balanceBefore.subtract(paymentAmount),
                balancesAfter.get(sourceAccountId),
                "Сума оплати має бути списана з обраного рахунку");
    }

    @Test
    @DisplayName("TC-026: пошук операцій за діапазоном дат ДД.ММ.РРРР — таблиця операцій поточного місяця")
    void searchByDateRange() {
        // arrange: операція поточною датою — відкриття ощадного рахунку з внеском із рахунку А
        registerFreshUser();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href*='overview.htm']"))).click();
        String accountA = readAccountBalances().keySet().iterator().next();
        openSecondSavingsAccount();
        LocalDate today = LocalDate.now();
        DateTimeFormatter ddMMyyyy = DateTimeFormatter.ofPattern("dd.MM.yyyy");

        // act
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Find Transactions"))).click();
        waitForSelectOptions(By.id("accountId"), 1).selectByVisibleText(accountA);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("fromDate")))
                .sendKeys(today.withDayOfMonth(1).format(ddMMyyyy));
        driver.findElement(By.id("toDate")).sendKeys(today.format(ddMMyyyy));
        driver.findElement(By.id("findByDateRange")).click();

        // assert — demo вимагає MM-DD-YYYY і відповідає «Invalid date format»: BUG-012
        wait.until(d -> isShown(By.id("resultContainer")) || isShown(By.id("errorContainer"))
                || d.findElement(By.id("rightPanel")).getText().contains("Invalid date format"));
        assertAll("TC-026",
                () -> assertFalse(driver.findElement(By.id("rightPanel")).getText().contains("Invalid date format"),
                        "Формат ДД.ММ.РРРР має прийматися (F-90)"),
                () -> assertTrue(isShown(By.id("resultContainer")), "Має відобразитися таблиця операцій"),
                () -> assertFalse(driver.findElements(By.cssSelector("#transactionBody tr")).isEmpty(),
                        "У таблиці має бути операція поточного місяця")
        );
    }

    @Test
    @DisplayName("TC-028: заявка на кредит 1000.00 із внеском 200.00 (20 %) — статус Approved і новий рахунок")
    void loanRequestWithTwentyPercentDownPaymentIsApproved() {
        // arrange: передумова кейсу — на рахунку А доступно ≥ 200.00
        registerFreshUser();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href*='overview.htm']"))).click();
        Map.Entry<String, BigDecimal> accountA = readAccountBalances().entrySet().iterator().next();
        assumeTrue(accountA.getValue().compareTo(new BigDecimal("200.00")) >= 0,
                "Передумова TC-028 недосяжна: demo відкриває рахунок із " + accountA.getValue()
                        + " (потрібно ≥ 200.00, налаштування Admin Page змінювати заборонено, п. 5.4)");

        // act
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Request Loan"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("amount"))).sendKeys("1000.00");
        driver.findElement(By.id("downPayment")).sendKeys("200.00");
        waitForSelectOptions(By.id("fromAccountId"), 1).selectByVisibleText(accountA.getKey());
        driver.findElement(By.cssSelector("input[value='Apply Now']")).click();

        // assert — 01.12.2026 demo відповідає 500 на requestLoan: BUG-024
        // чекаємо будь-яку відповідь — рішення або помилку, а не лише очікуваний результат
        wait.until(d -> isShown(By.id("requestLoanError"))
                || d.findElement(By.id("rightPanel")).getText().contains("Error")
                || (isShown(By.id("loanStatus")) && !d.findElement(By.id("loanStatus")).getText().isBlank()));
        String panel = driver.findElement(By.id("rightPanel")).getText();
        assertAll("TC-028",
                () -> assertFalse(isShown(By.id("requestLoanError")) || panel.contains("Error"),
                        "Замість рішення demo показало помилку: " + panel),
                () -> assertTrue(isShown(By.id("loanStatus"))
                                && "Approved".equals(driver.findElement(By.id("loanStatus")).getText().trim()),
                        "Очікували Status: Approved, на сторінці: " + panel),
                () -> assertTrue(isShown(By.id("newAccountId"))
                                && !driver.findElement(By.id("newAccountId")).getText().isBlank(),
                        "Має відображатися номер нового кредитного рахунку")
        );
    }

    // --- Допоміжні методи ---

    private void openIndex() {
        driver.get(BASE_URL + "index.htm");
    }

    private Credentials registerFreshUser() {
        String username = uniqueUsername();
        String password = "Password123!";

        openIndex();
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Register"))).click();
        fillRegistrationForm(username, password);
        driver.findElement(By.cssSelector("input[value='Register']")).click();

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.id("rightPanel"), "Your account was created successfully"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.linkText("Log Out")));
        return new Credentials(username, password);
    }

    private Credentials registerFreshUserAndLogOut() {
        Credentials creds = registerFreshUser();
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Log Out"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginPanel")));
        return creds;
    }

    private void fillRegistrationForm(String username, String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("customerForm")));
        driver.findElement(By.id("customer.firstName")).sendKeys("Galychanyn");
        driver.findElement(By.id("customer.lastName")).sendKeys("Technatovych");
        driver.findElement(By.id("customer.address.street")).sendKeys("Borshchagivska 148");
        driver.findElement(By.id("customer.address.city")).sendKeys("Kyiv");
        driver.findElement(By.id("customer.address.state")).sendKeys("Kyiv city");
        driver.findElement(By.id("customer.address.zipCode")).sendKeys("03056");
        driver.findElement(By.id("customer.phoneNumber")).sendKeys("0111234567");
        driver.findElement(By.id("customer.ssn")).sendKeys("123456789");
        if (!username.isEmpty()) {
            driver.findElement(By.id("customer.username")).sendKeys(username);
        }
        driver.findElement(By.id("customer.password")).sendKeys(password);
        driver.findElement(By.id("repeatedPassword")).sendKeys(password);
    }

    private void openSecondSavingsAccount() {
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Open New Account"))).click();
        Select typeSelect = waitForSelectOptions(By.id("type"), 2);
        typeSelect.selectByVisibleText("SAVINGS");
        Select fromAccountSelect = waitForSelectOptions(By.id("fromAccountId"), 1);
        fromAccountSelect.selectByIndex(0);
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("input[value='Open New Account']"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("newAccountId")));
    }

    private Select waitForSelectOptions(By locator, int minOptions) {
        wait.until(d -> {
            List<WebElement> selects = d.findElements(locator);
            if (selects.isEmpty() || !selects.get(0).isDisplayed()) {
                return false;
            }
            return new Select(selects.get(0)).getOptions().size() >= minOptions;
        });
        return new Select(driver.findElement(locator));
    }

    private Map<String, BigDecimal> readAccountBalances() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("accountTable")));
        wait.until(d -> d.findElements(By.cssSelector("#accountTable tbody tr")).size() >= 2);

        Map<String, BigDecimal> balances = new LinkedHashMap<>();
        List<WebElement> rows = driver.findElements(By.cssSelector("#accountTable tbody tr"));
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() == 3) {
                String accountText = cells.get(0).getText().trim();
                if (!"Total".equalsIgnoreCase(accountText) && !accountText.isEmpty()) {
                    balances.put(accountText, parseMoney(cells.get(1).getText()));
                }
            }
        }
        return balances;
    }

    private boolean isShown(By locator) {
        List<WebElement> found = driver.findElements(locator);
        return !found.isEmpty() && found.get(0).isDisplayed();
    }

    private static By byIdOrName(String key) {
        return By.cssSelector("[id='" + key + "'], [name='" + key + "']");
    }

    private static BigDecimal parseMoney(String text) {
        String cleaned = text.replace("$", "").replace(",", "").trim();
        return new BigDecimal(cleaned);
    }

    private static String uniqueUsername() {
        return "finkit_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    private record Credentials(String username, String password) {
    }
}
