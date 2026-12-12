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
        openPath(driver, "/trainee/trainings");
        return new TraineeTrainingsPage(driver, wait);
    }

    public TraineeTrainingsPage filter(String trainerName, String trainingType) {
        type("filter-trainerName", trainerName);
        selectValue("filter-trainingType", trainingType);
        clickAndWaitForNewPage("btn-apply-filters");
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
        clickAndWaitForNewPage(table.detailsLink(trainingName));
        return new TrainingDetailsPage(driver, wait);
    }

    public AddTrainingPage goToAddTraining() {
        clickAndWaitForNewPage("btn-add-training");
        return new AddTrainingPage(driver, wait);
    }
}
