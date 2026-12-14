package org.example.base;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.example.config.TestConfig;
import org.example.support.ScreenshotOnFailureExtension;

@ExtendWith(ScreenshotOnFailureExtension.class)
public abstract class BaseUiTest {

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeEach
    void startBrowser() {
        driver = TestConfig.createDriver(); // Starts a new browser for every test
        driver.manage().window().maximize(); // Maximizes the window, so the desktop layout is used.
        wait = new WebDriverWait(driver, TestConfig.timeout()); // Creates the explicit wait used by all page objects
    }

    @AfterEach
    void quitBrowser() {
        if (driver != null) {
            driver.quit(); // Closes the browser and ends the WebDriver session.
        }
    }

    public WebDriver driver() {
        return driver;
    }
}
