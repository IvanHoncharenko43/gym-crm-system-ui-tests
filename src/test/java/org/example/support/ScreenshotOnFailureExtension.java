package org.example.support;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.example.base.BaseUiTest;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class ScreenshotOnFailureExtension implements AfterTestExecutionCallback {

    @Override
    public void afterTestExecution(ExtensionContext context) throws Exception {
        if (context.getExecutionException().isEmpty()) {
            return;
        }
        WebDriver driver = ((BaseUiTest) context.getRequiredTestInstance()).driver();
        if (driver == null) {
            return;
        }
        Path dir = Path.of("target", "screenshots");
        Files.createDirectories(dir);
        String name = context.getRequiredTestClass().getSimpleName() + "_"
                + context.getDisplayName().replaceAll("[^A-Za-z0-9_-]", "_") + ".png";
        Path shot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath(); // Captures the browser window while it still shows the failed state.
        Files.copy(shot, dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
    }
}
