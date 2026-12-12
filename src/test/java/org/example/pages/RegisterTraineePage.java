package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.example.support.TraineeForm;

public class RegisterTraineePage extends BasePage {

    public RegisterTraineePage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-register-trainee");
    }

    public static RegisterTraineePage open(WebDriver driver, WebDriverWait wait) {
        openPath(driver, "/register/trainee");
        return new RegisterTraineePage(driver, wait);
    }

    public RegisterTraineePage fill(TraineeForm form) {
        type("input-firstName", form.firstName());
        type("input-lastName", form.lastName());
        setDate("input-dateOfBirth", form.dateOfBirth());
        type("input-address", form.address());
        type("input-password", form.password());
        type("input-confirmPassword", form.confirmPassword());
        return this;
    }

    public RegistrationSuccessPage submit() {
        clickAndWaitForNewPage("btn-save");
        return new RegistrationSuccessPage(driver, wait);
    }

    public RegisterTraineePage submitExpectingErrors() {
        clickAndWaitForNewPage("btn-save");
        return new RegisterTraineePage(driver, wait);
    }

    public String fieldError(String field) {
        return text("error-" + field);
    }

    public String inputValue(String field) {
        return value("input-" + field);
    }
}
