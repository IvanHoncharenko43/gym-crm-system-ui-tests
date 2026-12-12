package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage extends BasePage {

    public LoginPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-login");
    }

    public static LoginPage open(WebDriver driver, WebDriverWait wait) {
        openPath(driver, "/login");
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
        page.visible("error-form");
        return page;
    }

    private void submitCredentials(String username, String password) {
        type("input-username", username);
        type("input-password", password);
        clickAndWaitForNewPage("btn-login");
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
