package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TrainerProfilePage extends BasePage {

    public TrainerProfilePage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-trainer-profile");
    }

    public static TrainerProfilePage open(WebDriver driver, WebDriverWait wait) {
        openPath(driver, "/trainer/profile"); // Opens the trainer profile by URL.
        return new TrainerProfilePage(driver, wait);
    }

    public String lastName() {
        return text("text-lastName");
    }

    public String username() {
        return text("text-username");
    }

    public String specialization() {
        return text("text-specialization");
    }

    public String statusBadgeText() {
        return text("badge-status");
    }

    public boolean hasTrainee(String traineeUsername) {
        return isPresent("table-trainees")
                && !find("table-trainees").findElements(testId("trainee-row-" + traineeUsername)).isEmpty(); // Looks for the trainee's row inside the trainees table only.
    }

    public String traineeCell(String traineeUsername, String column) {
        return cellInRow("trainee-row-" + traineeUsername, column);
    }

    public String traineesEmptyState() {
        return text("empty-state-trainees");
    }

    public TrainerTrainingsPage goToTrainings() {
        clickAndWaitForNewPage("btn-trainings"); // Clicks "Trainings" and waits for the trainer's trainings list.
        return new TrainerTrainingsPage(driver, wait);
    }
}
