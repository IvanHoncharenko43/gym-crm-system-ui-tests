package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class RegistrationSuccessPage extends BasePage {

    public RegistrationSuccessPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-register-success");
    }

    public String username() {
        return text("text-username");
    }

    public String note() {
        return text("text-note");
    }

    public LoginPage goToLogin() {
        clickAndWaitForNewPage("btn-go-to-login"); // Clicks "Go to login" and waits for the login page.
        return new LoginPage(driver, wait);
    }
}
