package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ChangePasswordPage extends BasePage {

    public ChangePasswordPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-change-password");
    }

    public ChangePasswordPage fill(String currentPassword, String newPassword, String confirmPassword) {
        type("input-currentPassword", currentPassword);
        type("input-newPassword", newPassword);
        type("input-confirmPassword", confirmPassword);
        return this;
    }

    public LoginPage submit() {
        clickAndWaitForNewPage("btn-save");
        return new LoginPage(driver, wait);
    }

    public ChangePasswordPage submitExpectingErrors() {
        clickAndWaitForNewPage("btn-save");
        return new ChangePasswordPage(driver, wait);
    }

    public String fieldError(String field) {
        return text("error-" + field);
    }

    public String inputValue(String field) {
        return value("input-" + field);
    }
}
