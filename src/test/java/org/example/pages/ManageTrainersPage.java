package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ManageTrainersPage extends BasePage {

    public ManageTrainersPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-trainee-trainers");
    }

    public static ManageTrainersPage open(WebDriver driver, WebDriverWait wait) {
        openPath(driver, "/trainee/trainers"); // Opens the manage trainers page by URL.
        return new ManageTrainersPage(driver, wait);
    }

    public ManageTrainersPage filterBySpecialization(String specialization) {
        selectValue("filter-specialization", specialization); // Selects the specialization filter.
        clickAndWaitForNewPage("btn-apply-filters"); // Applies the filter and waits for the reloaded page.
        return new ManageTrainersPage(driver, wait);
    }

    public String selectedSpecialization() {
        return selectedValue("filter-specialization");
    }

    public ManageTrainersPage tickTrainer(String trainerUsername) {
        WebElement checkbox = find("checkbox-trainer-" + trainerUsername);
        if (!checkbox.isSelected()) { // Checks the current state, so a ticked checkbox is not unticked by mistake.
            checkbox.click(); // Ticks the trainer's checkbox.
        }
        return this;
    }

    public ManageTrainersPage save() {
        clickAndWaitForNewPage("btn-save"); // Saves the ticked trainers and waits for the reloaded page.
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
                .findElement(testId("cell-" + column)).getText().trim(); // Reads the cell of the trainer's row inside the available table.
    }

    public String assignedTrainerCell(String trainerUsername, String column) {
        return find("table-assigned-trainers").findElement(testId("trainer-row-" + trainerUsername))
                .findElement(testId("cell-" + column)).getText().trim(); // Reads the cell of the trainer's row inside the assigned table.
    }

    public int trainerRowCount(String trainerUsername) {
        return driver.findElements(testId("trainer-row-" + trainerUsername)).size(); // Counts the trainer's rows over the whole page, both tables.
    }

    private boolean isInTable(String tableTestId, String trainerUsername) {
        return isPresent(tableTestId)
                && !find(tableTestId).findElements(testId("trainer-row-" + trainerUsername)).isEmpty(); // Looks for the row inside the given table only.
    }
}
