package org.example.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class RegisterTrainerPage extends BasePage {

    public RegisterTrainerPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait, "page-register-trainer");
    }

    public static RegisterTrainerPage open(WebDriver driver, WebDriverWait wait) {
        openPath(driver, "/register/trainer"); // Opens the trainer registration page by URL.
        return new RegisterTrainerPage(driver, wait);
    }

    public RegisterTrainerPage fill(String firstName, String lastName, String specialization,
                                    String password, String confirmPassword) {
        type("input-firstName", firstName); // Types the first name.
        type("input-lastName", lastName); // Types the last name.
        specializationSelect().selectByValue(specialization == null ? "" : specialization); // Selects the specialization; "" keeps "Choose...".
        type("input-password", password); // Types the password.
        type("input-confirmPassword", confirmPassword); // Types the password confirmation.
        return this;
    }

    public RegistrationSuccessPage submit() {
        clickAndWaitForNewPage("btn-save"); // Submits the form and waits for the success page.
        return new RegistrationSuccessPage(driver, wait);
    }

    public RegisterTrainerPage submitExpectingErrors() {
        clickAndWaitForNewPage("btn-save"); // Submits the form and waits until the same page is rendered again with errors.
        return new RegisterTrainerPage(driver, wait);
    }

    public String fieldError(String field) {
        return text("error-" + field);
    }

    public String inputValue(String field) {
        return value("input-" + field);
    }

    public String selectedSpecialization() {
        String value = specializationSelect().getFirstSelectedOption().getDomProperty("value"); // Reads the value of the selected specialization option.
        return value == null ? "" : value;
    }

    private Select specializationSelect() {
        return new Select(find("input-specialization")); // Wraps the specialization dropdown in Selenium's Select helper.
    }
}
