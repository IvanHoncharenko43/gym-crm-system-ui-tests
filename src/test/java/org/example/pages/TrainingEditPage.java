package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.LocalDate;

public class TrainingEditPage extends BasePage {

    public TrainingEditPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-training-edit");
    }

    public TrainingEditPage changeName(String trainingName) {
        type("input-trainingName", trainingName); // Replaces the prefilled training name.
        return this;
    }

    public TrainingEditPage changeDate(LocalDate date) {
        setDate("input-trainingDate", date); // Replaces the training date without depending on the browser locale.
        return this;
    }

    public TrainingEditPage changeDuration(String durationMinutes) {
        type("input-duration", durationMinutes); // Replaces the prefilled duration.
        return this;
    }

    public TrainingDetailsPage save() {
        clickAndWaitForNewPage("btn-save"); // Saves the changes and waits for the details page.
        return new TrainingDetailsPage(driver, wait);
    }

    public TrainingEditPage saveExpectingErrors() {
        clickAndWaitForNewPage("btn-save"); // Saves the form and waits until the edit page is rendered again with errors.
        return new TrainingEditPage(driver, wait);
    }

    public TrainingDetailsPage discardChanges() {
        clickAndWaitForNewPage("btn-cancel"); // Clicks the form's "Cancel" and waits for the details page.
        return new TrainingDetailsPage(driver, wait);
    }

    public String fieldError(String field) {
        return text("error-" + field);
    }

    public String inputValue(String field) {
        return value("input-" + field);
    }

    public String trainer() {
        return text("text-trainer");
    }

    public String trainingType() {
        return text("text-trainingType");
    }

    public String fixedNote() {
        return text("text-fixed-note");
    }
}
