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
        Waits.visible(wait, rootTestId);
    }

    protected static void openPath(WebDriver driver, String path) {
        driver.get(url(path));
    }

    public static String url(String path) {
        return TestConfig.baseUrl() + path;
    }

    protected static By testId(String testId) {
        return Waits.testId(testId);
    }

    protected WebElement find(String testId) {
        return driver.findElement(testId(testId));
    }

    protected WebElement visible(String testId) {
        return Waits.visible(wait, testId);
    }

    protected boolean isPresent(String testId) {
        return !driver.findElements(testId(testId)).isEmpty();
    }

    protected String text(String testId) {
        return visible(testId).getText().trim();
    }

    protected String value(String testId) {
        String value = find(testId).getDomProperty("value");
        return value == null ? "" : value;
    }

    protected String cellInRow(String rowTestId, String column) {
        return find(rowTestId).findElement(testId("cell-" + column)).getText().trim();
    }

    protected String selectedValue(String testId) {
        String value = new Select(find(testId)).getFirstSelectedOption().getDomProperty("value");
        return value == null ? "" : value;
    }

    protected void selectValue(String testId, String value) {
        new Select(find(testId)).selectByValue(value == null ? "" : value);
    }

    protected void type(String testId, String text) {
        WebElement input = find(testId);
        input.clear();
        if (text != null && !text.isEmpty()) {
            input.sendKeys(text);
        }
    }

    protected void setDate(String testId, LocalDate date) {
        Inputs.setDate(driver, find(testId), date);
    }

    protected void clickAndWaitForNewPage(String testId) {
        clickAndWaitForNewPage(find(testId));
    }

    protected void clickAndWaitForNewPage(WebElement element) {
        WebElement root = find(rootTestId);
        element.click();
        wait.until(driver -> isDetached(root));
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

    public String flashError() {
        return text("flash-error");
    }

    public boolean isFlashSuccessDisplayed() {
        return isPresent("flash-success");
    }

    public boolean isFlashErrorDisplayed() {
        return isPresent("flash-error");
    }
}
