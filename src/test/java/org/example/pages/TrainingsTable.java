package org.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.example.support.Waits;

import java.util.List;
import java.util.Optional;

final class TrainingsTable {

    private static final By ROWS = By.cssSelector("[data-testid='table-trainings'] [data-testid^='training-row-']"); // Matches every training row, whose testid ends with an unknown DB id.

    private final WebDriver driver;

    TrainingsTable(WebDriver driver) {
        this.driver = driver;
    }

    Optional<WebElement> row(String trainingName) {
        List<WebElement> rows = driver.findElements(ROWS); // Finds all rows; an empty list when the table is not rendered.
        return rows.stream()
                .filter(row -> row.findElement(Waits.testId("cell-name")).getText().trim().equals(trainingName)) // Picks the row by the name in its own cell-name.
                .findFirst();
    }

    WebElement requiredRow(String trainingName) {
        return row(trainingName)
                .orElseThrow(() -> new IllegalStateException("No training row named '" + trainingName + "'"));
    }

    String cell(String trainingName, String column) {
        return requiredRow(trainingName).findElement(Waits.testId("cell-" + column)).getText().trim(); // Reads the cell inside this row, because cell testids repeat in every row.
    }

    WebElement detailsLink(String trainingName) {
        return requiredRow(trainingName).findElement(Waits.testId("link-details")); // Finds the details link inside this row.
    }

    long trainingId(String trainingName) {
        String testId = requiredRow(trainingName).getDomAttribute("data-testid"); // Reads the row testid training-row-{id} to get the DB id.
        return Long.parseLong(testId.substring("training-row-".length()));
    }
}
