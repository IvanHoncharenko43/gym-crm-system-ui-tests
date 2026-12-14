package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TraineeTrainingsPage extends BasePage {

    private final TrainingsTable table;

    public TraineeTrainingsPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-trainee-trainings");
        this.table = new TrainingsTable(driver);
    }

    public static TraineeTrainingsPage open(WebDriver driver, WebDriverWait wait) {
        openPath(driver, "/trainee/trainings"); // Opens the trainee's trainings list by URL.
        return new TraineeTrainingsPage(driver, wait);
    }

    public TraineeTrainingsPage filter(String trainerName, String trainingType) {
        type("filter-trainerName", trainerName); // Types the trainer name filter.
        selectValue("filter-trainingType", trainingType); // Selects the training type filter.
        clickAndWaitForNewPage("btn-apply-filters"); // Applies the filters and waits for the reloaded list.
        return new TraineeTrainingsPage(driver, wait);
    }

    public String trainerNameFilter() {
        return value("filter-trainerName");
    }

    public String selectedTrainingType() {
        return selectedValue("filter-trainingType");
    }

    public boolean hasTraining(String trainingName) {
        return table.row(trainingName).isPresent();
    }

    public String cell(String trainingName, String column) {
        return table.cell(trainingName, column);
    }

    public long trainingId(String trainingName) {
        return table.trainingId(trainingName);
    }

    public boolean isTableDisplayed() {
        return isPresent("table-trainings");
    }

    public String emptyState() {
        return text("empty-state");
    }

    public TrainingDetailsPage openDetails(String trainingName) {
        clickAndWaitForNewPage(table.detailsLink(trainingName)); // Clicks the training name in its row and waits for the details page.
        return new TrainingDetailsPage(driver, wait);
    }
}
