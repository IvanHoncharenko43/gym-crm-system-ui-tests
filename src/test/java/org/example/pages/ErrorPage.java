package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ErrorPage extends BasePage {

    public static final String FORBIDDEN = "page-error-403";
    public static final String NOT_FOUND = "page-error-404";
    public static final String GENERIC = "page-error";

    public ErrorPage(WebDriver driver, WebDriverWait wait, String rootTestId) {
        super(driver, wait, rootTestId);
    }

    public static ErrorPage open(WebDriver driver, WebDriverWait wait, String path, String rootTestId) {
        openPath(driver, path);
        return new ErrorPage(driver, wait, rootTestId);
    }

    public String message() {
        return text("text-error-message");
    }

    public TraineeProfilePage backToHomeAsTrainee() {
        clickAndWaitForNewPage("link-home");
        return new TraineeProfilePage(driver, wait);
    }
}
