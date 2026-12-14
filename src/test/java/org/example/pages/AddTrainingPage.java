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
        openPath(driver, "/trainings/new"); // Opens the add training page by URL.
        return new AddTrainingPage(driver, wait);
    }

    public String trainerOptionLabel(String trainerUsername) {
        return new Select(find("input-trainer")).getOptions().stream() // Reads all options of the trainer dropdown.
                .filter(option -> trainerUsername.equals(option.getDomProperty("value"))) // Picks the option whose value is the trainer username.
                .map(option -> option.getText().trim()) // Reads the visible label, e.g "Jane Smith (YOGA)".
                .findFirst()
                .orElse("");
    }

    public String trainingTypeNote() {
        return text("text-training-type-note");
    }

    public AddTrainingPage fill(String trainerUsername, String trainingName, LocalDate date, int durationMinutes) {
        new Select(find("input-trainer")).selectByValue(trainerUsername); // Selects the trainer by username.
        type("input-trainingName", trainingName); // Types the training name.
        setDate("input-trainingDate", date); // Sets the training date without depending on the browser locale.
        type("input-duration", String.valueOf(durationMinutes)); // Types the duration in minutes.
        return this;
    }

    public TraineeTrainingsPage submit() {
        clickAndWaitForNewPage("btn-save"); // Saves the training and waits for the trainings list.
        return new TraineeTrainingsPage(driver, wait);
    }
}
