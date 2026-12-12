package org.example.support;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class Waits {

    private Waits() {
    }

    public static By testId(String testId) {
        return By.cssSelector("[data-testid='" + testId + "']");
    }

    public static WebElement visible(WebDriverWait wait, String testId) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(testId(testId)));
    }

    public static WebElement clickable(WebDriverWait wait, String testId) {
        return wait.until(ExpectedConditions.elementToBeClickable(testId(testId)));
    }

    public static void urlContains(WebDriverWait wait, String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }
}
