package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.LocalDate;

public class AddTrainingPage extends BasePage {

    public AddTrainingPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-training-new");
    }

    public static AddTrainingPage open(WebDriver driver, WebDriverWait wait) {
        openPath(driver, "/trainings/new");
        return new AddTrainingPage(driver, wait);
    }

    public String trainerOptionLabel(String trainerUsername) {
        return new Select(find("input-trainer")).getOptions().stream()
                .filter(option -> trainerUsername.equals(option.getDomProperty("value")))
                .map(option -> option.getText().trim())
                .findFirst()
                .orElse("");
    }

    public String trainingTypeNote() {
        return text("text-training-type-note");
    }

    public AddTrainingPage fill(String trainerUsername, String trainingName, LocalDate date, int durationMinutes) {
        new Select(find("input-trainer")).selectByValue(trainerUsername);
        type("input-trainingName", trainingName);
        setDate("input-trainingDate", date);
        type("input-duration", String.valueOf(durationMinutes));
        return this;
    }

    public TraineeTrainingsPage submit() {
        clickAndWaitForNewPage("btn-save");
        return new TraineeTrainingsPage(driver, wait);
    }
}
