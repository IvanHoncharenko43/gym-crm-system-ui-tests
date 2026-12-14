package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TraineeDeletePage extends BasePage {

    public TraineeDeletePage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-trainee-delete");
    }

    public String trainingsCount() {
        return text("text-trainings-count");
    }

    public String warning() {
        return text("text-warning");
    }

    public TraineeProfilePage keepProfile() {
        clickAndWaitForNewPage("btn-cancel"); // Clicks "Cancel" and waits for the profile, which is kept.
        return new TraineeProfilePage(driver, wait);
    }

    public LoginPage confirmDelete() {
        clickAndWaitForNewPage("btn-confirm-delete"); // Confirms the deletion; the user is logged out to the login page.
        return new LoginPage(driver, wait);
    }
}
