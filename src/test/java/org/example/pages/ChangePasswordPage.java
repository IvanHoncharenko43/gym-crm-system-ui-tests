package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ChangePasswordPage extends BasePage {

    public ChangePasswordPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-change-password");
    }

    public ChangePasswordPage fill(String currentPassword, String newPassword, String confirmPassword) {
        type("input-currentPassword", currentPassword); // Types the current password.
        type("input-newPassword", newPassword); // Types the new password.
        type("input-confirmPassword", confirmPassword); // Types the new password confirmation.
        return this;
    }

    public LoginPage submit() {
        clickAndWaitForNewPage("btn-save"); // Submits the change; the session ends and the login page loads.
        return new LoginPage(driver, wait);
    }

    public ChangePasswordPage submitExpectingErrors() {
        clickAndWaitForNewPage("btn-save"); // Submits the form and waits until the same page is rendered again with errors.
        return new ChangePasswordPage(driver, wait);
    }

    public String fieldError(String field) {
        return text("error-" + field);
    }

    public String inputValue(String field) {
        return value("input-" + field);
    }
}
