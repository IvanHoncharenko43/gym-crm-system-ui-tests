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
        clickAndWaitForNewPage("btn-cancel");
        return new TraineeProfilePage(driver, wait);
    }

    public LoginPage confirmDelete() {
        clickAndWaitForNewPage("btn-confirm-delete");
        return new LoginPage(driver, wait);
    }
}
