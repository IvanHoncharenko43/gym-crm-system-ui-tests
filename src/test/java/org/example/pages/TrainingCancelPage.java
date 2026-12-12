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
        clickAndWaitForNewPage("btn-cancel");
        return new TrainingDetailsPage(driver, wait);
    }

    public TraineeTrainingsPage confirmCancelAsTrainee() {
        clickAndWaitForNewPage("btn-confirm-cancel");
        return new TraineeTrainingsPage(driver, wait);
    }

    public TrainerTrainingsPage confirmCancelAsTrainer() {
        clickAndWaitForNewPage("btn-confirm-cancel");
        return new TrainerTrainingsPage(driver, wait);
    }
}
