package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TraineeEditPage extends BasePage {

    public TraineeEditPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-trainee-edit");
    }

    public TraineeEditPage changeLastName(String lastName) {
        type("input-lastName", lastName); // Replaces the prefilled last name.
        return this;
    }

    public TraineeEditPage changeAddress(String address) {
        type("input-address", address); // Replaces the prefilled address.
        return this;
    }

    public TraineeProfilePage save() {
        clickAndWaitForNewPage("btn-save"); // Saves the form and waits for the profile.
        return new TraineeProfilePage(driver, wait);
    }

    public TraineeEditPage saveExpectingErrors() {
        clickAndWaitForNewPage("btn-save"); // Saves the form and waits until the edit page is rendered again with errors.
        return new TraineeEditPage(driver, wait);
    }

    public TraineeProfilePage cancel() {
        clickAndWaitForNewPage("btn-cancel"); // Clicks "Cancel" and waits for the profile.
        return new TraineeProfilePage(driver, wait);
    }

    public String fieldError(String field) {
        return text("error-" + field);
    }

    public String inputValue(String field) {
        return value("input-" + field);
    }

    public String username() {
        return text("text-username");
    }
}
