package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ErrorPage extends BasePage {

    public static final String FORBIDDEN = "page-error-403";
    public static final String NOT_FOUND = "page-error-404";

    public ErrorPage(WebDriver driver, WebDriverWait wait, String rootTestId) {
        super(driver, wait, rootTestId);
    }

    public static ErrorPage open(WebDriver driver, WebDriverWait wait, String path, String rootTestId) {
        openPath(driver, path); // Opens a URL that is expected to end on this error page.
        return new ErrorPage(driver, wait, rootTestId);
    }

    public String message() {
        return text("text-error-message");
    }

    public TraineeProfilePage backToHomeAsTrainee() {
        clickAndWaitForNewPage("link-home"); // Clicks "Back to home"; "/" redirects a trainee to the profile.
        return new TraineeProfilePage(driver, wait);
    }
}
