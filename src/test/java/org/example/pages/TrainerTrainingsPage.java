package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TrainerTrainingsPage extends BasePage {

    private final TrainingsTable table;

    public TrainerTrainingsPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-trainer-trainings");
        this.table = new TrainingsTable(driver);
    }

    public static TrainerTrainingsPage open(WebDriver driver, WebDriverWait wait) {
        openPath(driver, "/trainer/trainings");
        return new TrainerTrainingsPage(driver, wait);
    }

    public boolean hasTraining(String trainingName) {
        return table.row(trainingName).isPresent();
    }

    public String cell(String trainingName, String column) {
        return table.cell(trainingName, column);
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
}
