package org.example.flows;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.example.pages.LoginPage;
import org.example.pages.RegisterTraineePage;
import org.example.pages.RegisterTrainerPage;
import org.example.pages.RegistrationSuccessPage;
import org.example.pages.TraineeProfilePage;
import org.example.pages.TrainerProfilePage;
import org.example.support.TestData;
import org.example.support.TraineeForm;

public class AccountFlows {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public AccountFlows(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public UserAccount registerTrainee() {
        TraineeForm form = TraineeForm.valid();
        RegistrationSuccessPage success = RegisterTraineePage.open(driver, wait).fill(form).submit();
        return new UserAccount(form.firstName(), form.lastName(), success.username(), form.password());
    }

    public UserAccount registerTrainer(String specialization) {
        String firstName = TestData.firstName();
        String lastName = TestData.lastName();
        RegistrationSuccessPage success = RegisterTrainerPage.open(driver, wait)
                .fill(firstName, lastName, specialization, TestData.VALID_PASSWORD, TestData.VALID_PASSWORD)
                .submit();
        return new UserAccount(firstName, lastName, success.username(), TestData.VALID_PASSWORD);
    }

    public TraineeProfilePage loginAsTrainee(UserAccount trainee) {
        return LoginPage.open(driver, wait).loginAsTrainee(trainee.username(), trainee.password());
    }

    public TrainerProfilePage loginAsTrainer(UserAccount trainer) {
        return LoginPage.open(driver, wait).loginAsTrainer(trainer.username(), trainer.password());
    }
}
