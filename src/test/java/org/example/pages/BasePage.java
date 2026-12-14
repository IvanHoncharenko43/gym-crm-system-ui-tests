package org.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.example.config.TestConfig;
import org.example.support.Inputs;
import org.example.support.Waits;

import java.time.LocalDate;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    private final String rootTestId;

    protected BasePage(WebDriver driver, WebDriverWait wait, String rootTestId) {
        this.driver = driver;
        this.wait = wait;
        this.rootTestId = rootTestId;
        Waits.visible(wait, rootTestId); // Waits for the page root, so every page object starts on a loaded page.
    }

    protected static void openPath(WebDriver driver, String path) {
        driver.get(url(path)); // Opens the page by URL and blocks until the browser has loaded it.
    }

    public static String url(String path) {
        return TestConfig.baseUrl() + path;
    }

    protected static By testId(String testId) {
        return Waits.testId(testId);
    }

    protected WebElement find(String testId) {
        return driver.findElement(testId(testId)); // Finds the element now, without waiting; fails if it is not in the page.
    }

    protected WebElement visible(String testId) {
        return Waits.visible(wait, testId);
    }

    protected boolean isPresent(String testId) {
        return !driver.findElements(testId(testId)).isEmpty();
    }

    protected String text(String testId) {
        return visible(testId).getText().trim(); // Reads the visible text after waiting for the element to be shown.
    }

    protected String value(String testId) {
        String value = find(testId).getDomProperty("value"); // Reads the current input value (what the user sees)
        return value == null ? "" : value;
    }

    protected String cellInRow(String rowTestId, String column) {
        return find(rowTestId).findElement(testId("cell-" + column)).getText().trim(); // Searches the cell inside the row, because cell testids repeat in every row.
    }

    protected String selectedValue(String testId) {
        String value = new Select(find(testId)).getFirstSelectedOption().getDomProperty("value"); // Reads the value of the selected option of the select.
        return value == null ? "" : value;
    }

    protected void selectValue(String testId, String value) {
        new Select(find(testId)).selectByValue(value == null ? "" : value); // Selects the option by its value; "" is the empty "All" / "Choose..." option.
    }

    protected void type(String testId, String text) {
        WebElement input = find(testId);
        input.clear(); // Clears the field first, so prefilled values are replaced, not appended to.
        if (text != null && !text.isEmpty()) {
            input.sendKeys(text); // Types the text like a user.
        }
    }

    protected void setDate(String testId, LocalDate date) {
        Inputs.setDate(driver, find(testId), date);
    }

    protected void clickAndWaitForNewPage(String testId) {
        clickAndWaitForNewPage(find(testId));
    }

    protected void clickAndWaitForNewPage(WebElement element) {
        WebElement root = find(rootTestId); // Remembers the root of the current page before leaving it.
        element.click(); // Clicks the link or button that loads the next page.
        wait.until(driver -> isDetached(root)); // Waits until the old page root is gone, so the next page object never reads the old page.
    }

    private static boolean isDetached(WebElement element) {
        try {
            element.isEnabled();
            return false;
        } catch (StaleElementReferenceException e) {
            return true;
        } catch (WebDriverException e) {
            if (e.getMessage() != null && e.getMessage().contains("does not belong to the document")) {
                return true;
            }
            throw e;
        }
    }

    public String currentUser() {
        return text("text-current-user");
    }

    public boolean isLoggedIn() {
        return isPresent("text-current-user");
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public String role() {
        return text("badge-role");
    }

    public LoginPage logout() {
        clickAndWaitForNewPage("btn-logout");
        return new LoginPage(driver, wait);
    }

    public ChangePasswordPage goToChangePassword() {
        clickAndWaitForNewPage("nav-password");
        return new ChangePasswordPage(driver, wait);
    }

    public String flashSuccess() {
        return text("flash-success");
    }

    public String flashInfo() {
        return text("flash-info");
    }

    public boolean isFlashSuccessDisplayed() {
        return isPresent("flash-success");
    }

    public boolean isFlashErrorDisplayed() {
        return isPresent("flash-error");
    }
}
