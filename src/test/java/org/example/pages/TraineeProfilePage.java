package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TraineeProfilePage extends BasePage {

    public TraineeProfilePage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-trainee-profile");
    }

    public static TraineeProfilePage open(WebDriver driver, WebDriverWait wait) {
        openPath(driver, "/trainee/profile");
        return new TraineeProfilePage(driver, wait);
    }

    public String firstName() {
        return text("text-firstName");
    }

    public String lastName() {
        return text("text-lastName");
    }

    public String username() {
        return text("text-username");
    }

    public String dateOfBirth() {
        return text("text-dateOfBirth");
    }

    public String address() {
        return text("text-address");
    }

    public String statusBadgeText() {
        return text("badge-status");
    }

    public boolean hasTrainer(String trainerUsername) {
        return isPresent("table-trainers")
                && !find("table-trainers").findElements(testId("trainer-row-" + trainerUsername)).isEmpty();
    }

    public String trainerCell(String trainerUsername, String column) {
        return cellInRow("trainer-row-" + trainerUsername, column);
    }

    public ManageTrainersPage goToManageTrainers() {
        clickAndWaitForNewPage("btn-manage-trainers");
        return new ManageTrainersPage(driver, wait);
    }

    public TraineeTrainingsPage goToTrainings() {
        clickAndWaitForNewPage("btn-trainings");
        return new TraineeTrainingsPage(driver, wait);
    }

    public AddTrainingPage goToAddTraining() {
        clickAndWaitForNewPage("btn-add-training");
        return new AddTrainingPage(driver, wait);
    }

    public TraineeDeletePage goToDelete() {
        clickAndWaitForNewPage("btn-delete");
        return new TraineeDeletePage(driver, wait);
    }

    public TraineeEditPage edit() {
        clickAndWaitForNewPage("btn-edit");
        return new TraineeEditPage(driver, wait);
    }

    public TraineeProfilePage toggleStatus() {
        clickAndWaitForNewPage("btn-toggle-status");
        return new TraineeProfilePage(driver, wait);
    }

    public String toggleStatusLabel() {
        return text("btn-toggle-status");
    }

    public boolean isInactiveNoteDisplayed() {
        return isPresent("text-inactive-note") && find("text-inactive-note").isDisplayed();
    }

    public String inactiveNote() {
        return text("text-inactive-note");
    }

    public boolean isManageTrainersEnabled() {
        return find("btn-manage-trainers").isEnabled();
    }

    public boolean isAddTrainingEnabled() {
        return find("btn-add-training").isEnabled();
    }
}
