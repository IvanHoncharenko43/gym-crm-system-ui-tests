package org.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.example.support.Waits;

import java.util.List;
import java.util.Optional;

final class TrainingsTable {

    private static final By ROWS = By.cssSelector("[data-testid='table-trainings'] [data-testid^='training-row-']");

    private final WebDriver driver;

    TrainingsTable(WebDriver driver) {
        this.driver = driver;
    }

    Optional<WebElement> row(String trainingName) {
        List<WebElement> rows = driver.findElements(ROWS);
        return rows.stream()
                .filter(row -> row.findElement(Waits.testId("cell-name")).getText().trim().equals(trainingName))
                .findFirst();
    }

    WebElement requiredRow(String trainingName) {
        return row(trainingName)
                .orElseThrow(() -> new IllegalStateException("No training row named '" + trainingName + "'"));
    }

    String cell(String trainingName, String column) {
        return requiredRow(trainingName).findElement(Waits.testId("cell-" + column)).getText().trim();
    }

    WebElement detailsLink(String trainingName) {
        return requiredRow(trainingName).findElement(Waits.testId("link-details"));
    }

    long trainingId(String trainingName) {
        String testId = requiredRow(trainingName).getDomAttribute("data-testid");
        return Long.parseLong(testId.substring("training-row-".length()));
    }
}
