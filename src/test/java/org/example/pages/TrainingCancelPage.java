package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TrainingCancelPage extends BasePage {

    public TrainingCancelPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-training-cancel");
    }

    public String warning() {
        return text("text-warning");
    }

    public TrainingDetailsPage keepTraining() {
        clickAndWaitForNewPage("btn-cancel"); // Clicks "Keep training" (btn-cancel) and waits for the details page.
        return new TrainingDetailsPage(driver, wait);
    }

    public TraineeTrainingsPage confirmCancelAsTrainee() {
        clickAndWaitForNewPage("btn-confirm-cancel"); // Confirms the cancellation, which deletes the training, and waits for the trainee's list.
        return new TraineeTrainingsPage(driver, wait);
    }
}
