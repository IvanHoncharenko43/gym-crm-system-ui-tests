package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TrainingDetailsPage extends BasePage {

    public TrainingDetailsPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-training-details");
    }

    public static TrainingDetailsPage open(WebDriver driver, WebDriverWait wait, long trainingId) {
        openPath(driver, "/trainings/" + trainingId); // Opens the training details directly by id.
        return new TrainingDetailsPage(driver, wait);
    }

    public String trainingName() {
        return text("text-trainingName");
    }

    public String trainingDate() {
        return text("text-trainingDate");
    }

    public String trainingType() {
        return text("text-trainingType");
    }

    public String trainer() {
        return text("text-trainer");
    }

    public String trainee() {
        return text("text-trainee");
    }

    public String duration() {
        return text("text-duration");
    }

    public String statusBadgeText() {
        return text("badge-training-status");
    }

    public boolean isEditAvailable() {
        return isPresent("btn-edit");
    }

    public boolean isCancelAvailable() {
        return isPresent("btn-cancel-training");
    }

    public TrainingEditPage edit() {
        clickAndWaitForNewPage("btn-edit"); // Clicks "Edit" and waits for the edit form.
        return new TrainingEditPage(driver, wait);
    }

    public TrainingCancelPage cancelTraining() {
        clickAndWaitForNewPage("btn-cancel-training"); // Clicks "Cancel training" and waits for the confirmation page.
        return new TrainingCancelPage(driver, wait);
    }

    public TraineeTrainingsPage backToTraineeTrainings() {
        clickAndWaitForNewPage("link-back"); // Clicks "Back to trainings" and waits for the trainee's list.
        return new TraineeTrainingsPage(driver, wait);
    }
}
