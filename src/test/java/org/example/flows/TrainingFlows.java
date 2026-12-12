package org.example.flows;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.example.pages.AddTrainingPage;
import org.example.pages.ManageTrainersPage;
import org.example.pages.TraineeTrainingsPage;
import org.example.support.TestData;

import java.time.LocalDate;

public class TrainingFlows {

    public static final int DEFAULT_DURATION = 60;
    public static final int DAYS_AHEAD = 7;

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final AccountFlows accountFlows;

    public TrainingFlows(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
        this.accountFlows = new AccountFlows(driver, wait);
    }

    public ManageTrainersPage assignTrainer(String trainerUsername) {
        return ManageTrainersPage.open(driver, wait).tickTrainer(trainerUsername).save();
    }

    public TraineeTrainingsPage addTraining(String trainerUsername, String name, LocalDate date, int durationMinutes) {
        return AddTrainingPage.open(driver, wait).fill(trainerUsername, name, date, durationMinutes).submit();
    }

    public PlannedTraining createPlannedTraining(String type) {
        UserAccount trainer = accountFlows.registerTrainer(type);
        UserAccount trainee = accountFlows.registerTrainee();
        accountFlows.loginAsTrainee(trainee);
        assignTrainer(trainer.username());
        PlannedTraining training = new PlannedTraining(TestData.trainingName(), TestData.futureDate(DAYS_AHEAD),
                DEFAULT_DURATION, type, trainer, trainee);
        addTraining(trainer.username(), training.name(), training.date(), training.durationMinutes());
        return training;
    }
}
