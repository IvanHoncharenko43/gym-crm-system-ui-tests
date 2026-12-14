package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage extends BasePage {

    public LoginPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-login");
    }

    public static LoginPage open(WebDriver driver, WebDriverWait wait) {
        openPath(driver, "/login"); // Opens the login page by URL.
        return new LoginPage(driver, wait);
    }

    public TraineeProfilePage loginAsTrainee(String username, String password) {
        submitCredentials(username, password);
        return new TraineeProfilePage(driver, wait);
    }

    public TrainerProfilePage loginAsTrainer(String username, String password) {
        submitCredentials(username, password);
        return new TrainerProfilePage(driver, wait);
    }

    public LoginPage loginExpectingError(String username, String password) {
        submitCredentials(username, password);
        LoginPage page = new LoginPage(driver, wait);
        page.visible("error-form"); // Waits for the error, which is shown only after the redirect to /login?error.
        return page;
    }

    private void submitCredentials(String username, String password) {
        type("input-username", username); // Types the username.
        type("input-password", password); // Types the password.
        clickAndWaitForNewPage("btn-login"); // Submits the form and waits until the login page is replaced.
    }

    public String formError() {
        return text("error-form");
    }

    public String usernameValue() {
        return value("input-username");
    }

    public String passwordValue() {
        return value("input-password");
    }
}
