package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TraineeProfilePage extends BasePage {

    public TraineeProfilePage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-trainee-profile");
    }

    public static TraineeProfilePage open(WebDriver driver, WebDriverWait wait) {
        openPath(driver, "/trainee/profile"); // Opens the trainee profile by URL.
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

    public String address() {
        return text("text-address");
    }

    public String statusBadgeText() {
        return text("badge-status");
    }

    public boolean hasTrainer(String trainerUsername) {
        return isPresent("table-trainers")
                && !find("table-trainers").findElements(testId("trainer-row-" + trainerUsername)).isEmpty(); // Looks for the trainer's row inside the trainers table only.
    }

    public String trainerCell(String trainerUsername, String column) {
        return cellInRow("trainer-row-" + trainerUsername, column);
    }

    public ManageTrainersPage goToManageTrainers() {
        clickAndWaitForNewPage("btn-manage-trainers"); // Clicks "Manage trainers" and waits for that page.
        return new ManageTrainersPage(driver, wait);
    }

    public AddTrainingPage goToAddTraining() {
        clickAndWaitForNewPage("btn-add-training"); // Clicks "Add training" and waits for the form.
        return new AddTrainingPage(driver, wait);
    }

    public TraineeDeletePage goToDelete() {
        clickAndWaitForNewPage("btn-delete"); // Clicks "Delete profile" and waits for the confirmation page.
        return new TraineeDeletePage(driver, wait);
    }

    public TraineeEditPage edit() {
        clickAndWaitForNewPage("btn-edit"); // Clicks "Edit" and waits for the edit form.
        return new TraineeEditPage(driver, wait);
    }

    public TraineeProfilePage toggleStatus() {
        clickAndWaitForNewPage("btn-toggle-status"); // Posts the status change and waits until the profile is reloaded.
        return new TraineeProfilePage(driver, wait);
    }

    public String toggleStatusLabel() {
        return text("btn-toggle-status");
    }

    public boolean isInactiveNoteDisplayed() {
        return isPresent("text-inactive-note") && find("text-inactive-note").isDisplayed(); // Checks presence first, so a missing note gives false instead of an error.
    }

    public String inactiveNote() {
        return text("text-inactive-note");
    }

    public boolean isManageTrainersEnabled() {
        return find("btn-manage-trainers").isEnabled(); // False only for the disabled button rendered for an inactive profile.
    }

    public boolean isAddTrainingEnabled() {
        return find("btn-add-training").isEnabled(); // False only for the disabled button rendered for an inactive profile.
    }
}
