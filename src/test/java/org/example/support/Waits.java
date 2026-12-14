package org.example.support;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class Waits {

    private Waits() {
    }

    public static By testId(String testId) {
        return By.cssSelector("[data-testid='" + testId + "']"); // Locates by data-testid
    }

    public static WebElement visible(WebDriverWait wait, String testId) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(testId(testId))); // Waits until the element is in the page and shown.
    }
}
