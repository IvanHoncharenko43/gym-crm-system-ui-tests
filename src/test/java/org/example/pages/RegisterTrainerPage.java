package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class RegisterTrainerPage extends BasePage {

    public RegisterTrainerPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-register-trainer");
    }

    public static RegisterTrainerPage open(WebDriver driver, WebDriverWait wait) {
        openPath(driver, "/register/trainer");
        return new RegisterTrainerPage(driver, wait);
    }

    public RegisterTrainerPage fill(String firstName, String lastName, String specialization,
                                    String password, String confirmPassword) {
        type("input-firstName", firstName);
        type("input-lastName", lastName);
        specializationSelect().selectByValue(specialization == null ? "" : specialization);
        type("input-password", password);
        type("input-confirmPassword", confirmPassword);
        return this;
    }

    public RegistrationSuccessPage submit() {
        clickAndWaitForNewPage("btn-save");
        return new RegistrationSuccessPage(driver, wait);
    }

    public RegisterTrainerPage submitExpectingErrors() {
        clickAndWaitForNewPage("btn-save");
        return new RegisterTrainerPage(driver, wait);
    }

    public String fieldError(String field) {
        return text("error-" + field);
    }

    public String inputValue(String field) {
        return value("input-" + field);
    }

    public String selectedSpecialization() {
        String value = specializationSelect().getFirstSelectedOption().getDomProperty("value");
        return value == null ? "" : value;
    }

    private Select specializationSelect() {
        return new Select(find("input-specialization"));
    }
}
