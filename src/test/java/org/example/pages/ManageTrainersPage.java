package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ManageTrainersPage extends BasePage {

    public ManageTrainersPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-trainee-trainers");
    }

    public static ManageTrainersPage open(WebDriver driver, WebDriverWait wait) {
        openPath(driver, "/trainee/trainers");
        return new ManageTrainersPage(driver, wait);
    }

    public ManageTrainersPage filterBySpecialization(String specialization) {
        selectValue("filter-specialization", specialization);
        clickAndWaitForNewPage("btn-apply-filters");
        return new ManageTrainersPage(driver, wait);
    }

    public String selectedSpecialization() {
        return selectedValue("filter-specialization");
    }

    public ManageTrainersPage tickTrainer(String trainerUsername) {
        WebElement checkbox = find("checkbox-trainer-" + trainerUsername);
        if (!checkbox.isSelected()) {
            checkbox.click();
        }
        return this;
    }

    public ManageTrainersPage save() {
        clickAndWaitForNewPage("btn-save");
        return new ManageTrainersPage(driver, wait);
    }

    public boolean isAssigned(String trainerUsername) {
        return isInTable("table-assigned-trainers", trainerUsername);
    }

    public boolean isAvailable(String trainerUsername) {
        return isInTable("table-available-trainers", trainerUsername);
    }

    public String availableTrainerCell(String trainerUsername, String column) {
        return find("table-available-trainers").findElement(testId("trainer-row-" + trainerUsername))
                .findElement(testId("cell-" + column)).getText().trim();
    }

    public String assignedTrainerCell(String trainerUsername, String column) {
        return find("table-assigned-trainers").findElement(testId("trainer-row-" + trainerUsername))
                .findElement(testId("cell-" + column)).getText().trim();
    }

    public int trainerRowCount(String trainerUsername) {
        return driver.findElements(testId("trainer-row-" + trainerUsername)).size();
    }

    private boolean isInTable(String tableTestId, String trainerUsername) {
        return isPresent(tableTestId)
                && !find(tableTestId).findElements(testId("trainer-row-" + trainerUsername)).isEmpty();
    }
}
