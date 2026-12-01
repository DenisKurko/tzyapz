package ua.kpi.tzyapz.finkit.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * UI-тести Selenium WebDriver для demo-застосунку ParaBank за сценаріями спринта 4
 * (TC-004, TC-005, TC-013, TC-014, TC-016, TC-018, TC-020, TC-024, TC-026, TC-028).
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

        WebElement rightPanel = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("rightPanel")));
        wait.until(ExpectedConditions.textToBePresentInElement(
                rightPanel, "Your account was created successfully"));
        WebElement logOutLink = wait.until(ExpectedConditions.visibilityOfElementLocated(By.linkText("Log Out")));

        assertTrue(rightPanel.getText().contains("Your account was created successfully"));
        assertTrue(logOutLink.isDisplayed());
    }

    @Test
    @DisplayName("TC-005: реєстрація без обов'язкового поля (порожній логін)")
    void emptyUsernameStaysOnForm() {
        openIndex();
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Register"))).click();
        fillRegistrationForm("", "Password123!");
        driver.findElement(By.cssSelector("input[value='Register']")).click();

        WebElement usernameError = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("customer.username.errors")));

        assertTrue(driver.getCurrentUrl().contains("register.htm"),
                "Очікували залишитися на register.htm, фактично: " + driver.getCurrentUrl());
        assertFalse(usernameError.getText().isBlank(),
                "Очікували повідомлення про обов'язковість поля логіна");
        assertTrue(driver.findElements(By.linkText("Log Out")).isEmpty(),
                "Меню авторизованого користувача не повинно з'являтися");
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

        WebElement leftPanel = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("leftPanel")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.linkText("Log Out")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("accountTable")));

        assertTrue(leftPanel.getText().contains("Welcome"),
                "У лівому меню має бути привітання 'Welcome'");
        assertTrue(driver.findElement(By.linkText("Log Out")).isDisplayed());
        assertTrue(driver.getCurrentUrl().contains("overview.htm"),
                "Після входу має відкритися огляд рахунків");
    }

    @Test
    @DisplayName("TC-014: вхід з неправильним паролем показує помилку")
    void loginWithWrongPasswordShowsError() {
        Credentials creds = registerFreshUserAndLogOut();

        openIndex();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginPanel")));
        driver.findElement(By.cssSelector("input[name='username']")).sendKeys(creds.username());
        driver.findElement(By.cssSelector("input[name='password']")).sendKeys("WrongPassword!999");
        driver.findElement(By.cssSelector("input[value='Log In']")).click();

        WebElement rightPanel = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("rightPanel")));
        wait.until(ExpectedConditions.textToBePresentInElement(
                rightPanel, "The username and password could not be verified."));

        assertTrue(rightPanel.getText().contains("The username and password could not be verified."));
        assertTrue(driver.findElements(By.linkText("Log Out")).isEmpty(),
                "Меню кабінету не повинно з'являтися при хибному паролі");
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
    @DisplayName("TC-020: переказ 100.00 між власними рахунками")
    void transferBetweenOwnAccounts() {
        registerFreshUser();
        openSecondSavingsAccount();

        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href*='overview.htm']"))).click();
        Map<String, BigDecimal> balancesBefore = readAccountBalances();
        assertTrue(balancesBefore.size() >= 2, "Для переказу між власними рахунками потрібно щонайменше 2 рахунки");

        BigDecimal transferAmount = new BigDecimal("100.00");

        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Transfer Funds"))).click();
        WebElement amountInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("amount")));
        Select fromSelect = waitForSelectOptions(By.id("fromAccountId"), 2);
        Select toSelect = waitForSelectOptions(By.id("toAccountId"), 2);

        String fromAccountId = fromSelect.getOptions().get(0).getText().trim();
        String toAccountId = toSelect.getOptions().get(1).getText().trim();
        fromSelect.selectByVisibleText(fromAccountId);
        toSelect.selectByVisibleText(toAccountId);

        amountInput.clear();
        amountInput.sendKeys("100.00");
        driver.findElement(By.cssSelector("input[value='Transfer']")).click();

        WebElement rightPanel = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("rightPanel")));
        wait.until(ExpectedConditions.textToBePresentInElement(rightPanel, "Transfer Complete!"));
        assertTrue(rightPanel.getText().contains("Transfer Complete!"));
        assertTrue(rightPanel.getText().contains("100.00"));

        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href*='overview.htm']"))).click();
        Map<String, BigDecimal> balancesAfter = readAccountBalances();

        assertEquals(
                balancesBefore.get(fromAccountId).subtract(transferAmount),
                balancesAfter.get(fromAccountId),
                "Баланс рахунку-джерела має зменшитися на 100.00");
        assertEquals(
                balancesBefore.get(toAccountId).add(transferAmount),
                balancesAfter.get(toAccountId),
                "Баланс рахунку-одержувача має збільшитися на 100.00");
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

        WebElement rightPanel = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("rightPanel")));
        wait.until(ExpectedConditions.textToBePresentInElement(rightPanel, "Bill Payment Complete"));
        assertTrue(rightPanel.getText().contains("Bill Payment Complete"));
        assertTrue(rightPanel.getText().contains("50.00"));

        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href*='overview.htm']"))).click();
        Map<String, BigDecimal> balancesAfter = readAccountBalances();

        assertEquals(
                balanceBefore.subtract(paymentAmount),
                balancesAfter.get(sourceAccountId),
                "Сума оплати має бути списана з обраного рахунку");
    }

    @Test
    @DisplayName("TC-026: пошук операцій за сумою (наявна та відсутня суми)")
    void searchByAmount() {
        registerFreshUser();

        // Створюємо операцію на відому суму 25.00 через Bill Pay
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Bill Pay"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(byIdOrName("payee.name"))).sendKeys("Utility Co");
        driver.findElement(byIdOrName("payee.address.street")).sendKeys("Politekhnichna 14");
        driver.findElement(byIdOrName("payee.address.city")).sendKeys("Kyiv");
        driver.findElement(byIdOrName("payee.address.state")).sendKeys("Kyiv");
        driver.findElement(byIdOrName("payee.address.zipCode")).sendKeys("03056");
        driver.findElement(byIdOrName("payee.phoneNumber")).sendKeys("0009876543");
        driver.findElement(byIdOrName("payee.accountNumber")).sendKeys("003456789");
        driver.findElement(byIdOrName("verifyAccount")).sendKeys("003456789");
        driver.findElement(byIdOrName("amount")).sendKeys("25.00");
        Select billFromSelect = waitForSelectOptions(byIdOrName("fromAccountId"), 1);
        String accountId = billFromSelect.getOptions().get(0).getText().trim();
        billFromSelect.selectByVisibleText(accountId);
        driver.findElement(By.cssSelector("input[value='Send Payment']")).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("rightPanel"), "Bill Payment Complete"));

        // 1. Пошук за наявною сумою 25.00
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Find Transactions"))).click();
        Select accountSelect = waitForSelectOptions(By.id("accountId"), 1);
        accountSelect.selectByVisibleText(accountId);

        WebElement amountInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("amount")));
        amountInput.clear();
        amountInput.sendKeys("25.00");
        driver.findElement(By.id("findByAmount")).click();

        WebElement transactionBody = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("transactionBody")));
        wait.until(d -> !d.findElements(By.cssSelector("#transactionBody tr")).isEmpty());
        assertTrue(transactionBody.getText().contains("25.00"),
                "У результатах пошуку має бути операція на суму 25.00");

        // 2. Пошук за відсутньою сумою 999999.99
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Find Transactions"))).click();
        Select accountSelectEmpty = waitForSelectOptions(By.id("accountId"), 1);
        accountSelectEmpty.selectByVisibleText(accountId);

        WebElement amountInputEmpty = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("amount")));
        amountInputEmpty.clear();
        amountInputEmpty.sendKeys("999999.99");
        driver.findElement(By.id("findByAmount")).click();

        wait.until(d -> {
            List<WebElement> resultContainers = d.findElements(By.id("resultContainer"));
            List<WebElement> errorContainers = d.findElements(By.id("errorContainer"));
            boolean resultShown = !resultContainers.isEmpty() && resultContainers.get(0).isDisplayed();
            boolean errorShown = !errorContainers.isEmpty() && errorContainers.get(0).isDisplayed();
            return resultShown || errorShown;
        });

        String rightPanelText = driver.findElement(By.id("rightPanel")).getText();
        List<WebElement> rows = driver.findElements(By.cssSelector("#transactionBody tr"));
        assertTrue(rows.isEmpty() || rightPanelText.toLowerCase().contains("no transactions found"),
                "Для відсутньої суми не повинно бути знайдено операцій");
    }

    @Test
    @DisplayName("TC-028: заявка на кредит отримує рішення Approved або Denied")
    void applicationGetsDecision() {
        registerFreshUser();

        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Request Loan"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("amount"))).sendKeys("50000");
        driver.findElement(By.id("downPayment")).sendKeys("10000");

        Select fromAccountSelect = waitForSelectOptions(By.id("fromAccountId"), 1);
        fromAccountSelect.selectByIndex(0);

        driver.findElement(By.cssSelector("input[value='Apply Now']")).click();

        WebElement result = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("requestLoanResult")));
        WebElement status = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loanStatus")));
        wait.until(d -> !status.getText().isBlank());

        String statusText = status.getText().trim();
        assertTrue(result.getText().contains("Loan Request Processed"),
                "Очікували заголовок 'Loan Request Processed', отримали: " + result.getText());
        assertTrue("Approved".equalsIgnoreCase(statusText) || "Denied".equalsIgnoreCase(statusText),
                "Статус заявки має бути Approved або Denied, отримали: " + statusText);

        if ("Denied".equalsIgnoreCase(statusText)) {
            WebElement deniedBlock = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("loanRequestDenied")));
            assertFalse(deniedBlock.getText().isBlank(),
                    "Для відхиленої заявки має відображатися пояснення");
        }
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
