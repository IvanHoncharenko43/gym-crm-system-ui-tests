package org.example.config;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.time.Duration;
import java.util.Map;

public final class TestConfig {

    private static final String DEFAULT_BASE_URL = "http://localhost:8080";
    private static final String DEFAULT_BROWSER = "chrome";
    private static final long DEFAULT_TIMEOUT_SECONDS = 10;

    private static final Map<String, Object> NO_PASSWORD_MANAGER = Map.of(
            "credentials_enable_service", false,
            "profile.password_manager_enabled", false,
            "profile.password_manager_leak_detection", false);

    private static final String REDUCED_MOTION = "--force-prefers-reduced-motion";

    private TestConfig() {
    }

    public static String baseUrl() {
        String url = System.getProperty("baseUrl", DEFAULT_BASE_URL);
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static String browser() {
        return System.getProperty("browser", DEFAULT_BROWSER).trim().toLowerCase();
    }

    public static Duration timeout() {
        return Duration.ofSeconds(Long.getLong("timeout", DEFAULT_TIMEOUT_SECONDS));
    }

    public static WebDriver createDriver() {
        return switch (browser()) {
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                options.setExperimentalOption("prefs", NO_PASSWORD_MANAGER); // Turns off the password manager, so its pop ups don't cover the page.
                options.addArguments(REDUCED_MOTION); // Turns off Bootstrap smooth scrolling, so clicks below the fold land on the target.
                yield new EdgeDriver(options);
            }
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                options.setExperimentalOption("prefs", NO_PASSWORD_MANAGER);
                options.addArguments(REDUCED_MOTION);
                yield new ChromeDriver(options);
            }
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser() + " (use chrome or edge)");
        };
    }
}
