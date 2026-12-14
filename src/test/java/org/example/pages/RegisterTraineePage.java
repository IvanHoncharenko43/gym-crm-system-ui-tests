package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.example.support.TraineeForm;

public class RegisterTraineePage extends BasePage {

    public RegisterTraineePage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-register-trainee");
    }

    public static RegisterTraineePage open(WebDriver driver, WebDriverWait wait) {
        openPath(driver, "/register/trainee"); // Opens the trainee registration page by URL.
        return new RegisterTraineePage(driver, wait);
    }

    public RegisterTraineePage fill(TraineeForm form) {
        type("input-firstName", form.firstName()); // Types the first name.
        type("input-lastName", form.lastName()); // Types the last name.
        setDate("input-dateOfBirth", form.dateOfBirth()); // Sets the date of birth without depending on the browser locale.
        type("input-address", form.address()); // Types the address.
        type("input-password", form.password()); // Types the password.
        type("input-confirmPassword", form.confirmPassword()); // Types the password confirmation.
        return this;
    }

    public RegistrationSuccessPage submit() {
        clickAndWaitForNewPage("btn-save"); // Submits the form and waits for the success page.
        return new RegistrationSuccessPage(driver, wait);
    }

    public RegisterTraineePage submitExpectingErrors() {
        clickAndWaitForNewPage("btn-save"); // Submits the form and waits until the same page is rendered again with errors.
        return new RegisterTraineePage(driver, wait);
    }

    public String fieldError(String field) {
        return text("error-" + field);
    }

    public String inputValue(String field) {
        return value("input-" + field);
    }
}
