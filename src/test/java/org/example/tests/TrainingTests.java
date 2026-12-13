package org.example.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.example.base.BaseUiTest;
import org.example.flows.AccountFlows;
import org.example.flows.PlannedTraining;
import org.example.flows.TrainingFlows;
import org.example.flows.UserAccount;
import org.example.pages.AddTrainingPage;
import org.example.pages.ErrorPage;
import org.example.pages.ManageTrainersPage;
import org.example.pages.TraineeProfilePage;
import org.example.pages.TraineeTrainingsPage;
import org.example.pages.TrainerProfilePage;
import org.example.pages.TrainerTrainingsPage;
import org.example.pages.TrainingCancelPage;
import org.example.pages.TrainingDetailsPage;
import org.example.pages.TrainingEditPage;
import org.example.support.Messages;
import org.example.support.TestData;

import java.time.LocalDate;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrainingTests extends BaseUiTest {

    private AccountFlows accountFlows;
    private TrainingFlows trainingFlows;

    @BeforeEach
    void setUpFlows() {
        accountFlows = new AccountFlows(driver, wait);
        trainingFlows = new TrainingFlows(driver, wait);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidTrainingChanges")
    void editTraining_invalidInput_showsFieldErrorAndKeepsTraining(String caseName, String field, String expectedError,
                                                                   UnaryOperator<TrainingEditPage> invalidChange,
                                                                   String enteredValue) {
        // Arrange
        PlannedTraining training = trainingFlows.createPlannedTraining(TestData.TYPE_YOGA); // Creates a trainer, a trainee and a future training.
        TrainingDetailsPage details = TraineeTrainingsPage.open(driver, wait).openDetails(training.name()); // Opens the training details from the list.
        TrainingEditPage editPage = details.edit(); // Opens the training edit form.

        // Act
        editPage = invalidChange.apply(editPage).saveExpectingErrors(); // Enters an invalid value and tries to save.

        // Assert
        assertEquals(expectedError, editPage.fieldError(field)); // Checks the error text under the invalid field.
        assertTrue(editPage.currentUrl().endsWith("/edit")); // Checks that the user stays on the edit form.
        assertEquals(enteredValue, editPage.inputValue(field)); // Checks that the entered value is kept in the form.
        assertEquals(training.trainer().fullName(), editPage.trainer()); // Checks that the unchanged trainer is shown.
        assertEquals(training.type(), editPage.trainingType()); // Checks that the unchanged training type is shown.
        assertEquals(Messages.TRAINING_FIXED_NOTE, editPage.fixedNote()); // Checks the hint that the trainer and type cannot change.

        details = editPage.discardChanges(); // Discards the changes and returns to the details.
        assertEquals(training.name(), details.trainingName()); // Checks that the training name did not change.
        assertEquals(training.date().toString(), details.trainingDate()); // Checks that the training date did not change.
        assertEquals(Messages.durationMinutes(training.durationMinutes()), details.duration()); // Checks that the duration did not change.
        assertEquals(Messages.TRAINING_PLANNED, details.statusBadgeText()); // Checks that the training is still planned.
        assertFalse(details.isFlashSuccessDisplayed()); // Checks that no update message is shown.
    }

    static Stream<Arguments> invalidTrainingChanges() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        return Stream.of(
                Arguments.of("blank name", "trainingName", Messages.TRAINING_NAME_BLANK,
                        (UnaryOperator<TrainingEditPage>) page -> page.changeName(""), ""),
                Arguments.of("duration 19 (below minimum)", "duration", Messages.DURATION_TOO_SHORT,
                        (UnaryOperator<TrainingEditPage>) page -> page.changeDuration("19"), "19"),
                Arguments.of("duration 361 (above maximum)", "duration", Messages.DURATION_TOO_LONG,
                        (UnaryOperator<TrainingEditPage>) page -> page.changeDuration("361"), "361"),
                Arguments.of("date today", "trainingDate", Messages.TRAINING_TOO_SOON,
                        (UnaryOperator<TrainingEditPage>) page -> page.changeDate(today), today.toString()),
                Arguments.of("past date", "trainingDate", Messages.TRAINING_TOO_SOON,
                        (UnaryOperator<TrainingEditPage>) page -> page.changeDate(yesterday), yesterday.toString()));
    }

    @Test
    void assignTrainerAndAddTraining_trainingVisibleToBothSides() {
        // Arrange
        UserAccount trainer = accountFlows.registerTrainer(TestData.TYPE_YOGA); // Registers a yoga trainer.
        UserAccount trainee = accountFlows.registerTrainee(); // Registers a trainee.
        TraineeProfilePage profile = accountFlows.loginAsTrainee(trainee); // Logs in as the trainee.
        String trainingName = TestData.trainingName();
        LocalDate trainingDate = TestData.futureDate(7);

        // Find the trainer among the available YOGA trainers
        ManageTrainersPage trainersPage = profile.goToManageTrainers() // Opens trainer management.
                .filterBySpecialization(TestData.TYPE_YOGA); // Filters the available trainers by the YOGA specialization.
        assertEquals(TestData.TYPE_YOGA, trainersPage.selectedSpecialization()); // Checks that the selected filter is kept after applying it.
        assertTrue(trainersPage.isAvailable(trainer.username())); // Checks that the trainer is among the available ones.
        assertEquals(TestData.TYPE_YOGA, trainersPage.availableTrainerCell(trainer.username(), "specialization")); // Checks the trainer's specialization in the table.
        assertFalse(trainersPage.isAssigned(trainer.username())); // Checks that the trainer is not assigned yet.

        // Assign the trainer
        trainersPage = trainersPage.tickTrainer(trainer.username()).save(); // Ticks the trainer and saves the list.
        assertEquals(Messages.TRAINERS_SAVED, trainersPage.flashSuccess()); // Checks the trainers saved message.
        assertTrue(trainersPage.isAssigned(trainer.username())); // Checks that the trainer appears among the assigned ones.
        assertFalse(trainersPage.isAvailable(trainer.username())); // Checks that the trainer is gone from the available ones.
        assertEquals(1, trainersPage.trainerRowCount(trainer.username())); // Checks that the trainer is in exactly one table.
        assertEquals(Messages.STATUS_ACTIVE, trainersPage.assignedTrainerCell(trainer.username(), "status")); // Checks the assigned trainer's status.

        // The profile lists the assigned trainer
        profile = TraineeProfilePage.open(driver, wait); // Opens the trainee profile.
        assertTrue(profile.hasTrainer(trainer.username())); // Checks that the trainer is in the "My trainers" table.
        assertEquals(trainer.fullName(), profile.trainerCell(trainer.username(), "name")); // Checks the trainer's name in the profile.
        assertEquals(TestData.TYPE_YOGA, profile.trainerCell(trainer.username(), "specialization")); // Checks the trainer's specialization in the profile.

        // Add a training with the assigned trainer
        AddTrainingPage addTrainingPage = profile.goToAddTraining(); // Opens the add training form.
        assertEquals(trainer.fullName() + " (" + TestData.TYPE_YOGA + ")", addTrainingPage.trainerOptionLabel(trainer.username())); // Checks that the list shows the trainer with their specialization.
        assertEquals(Messages.TRAINING_TYPE_NOTE, addTrainingPage.trainingTypeNote()); // Checks the training type hint.
        TraineeTrainingsPage trainingsPage = addTrainingPage
                .fill(trainer.username(), trainingName, trainingDate, 60) // Fills in the trainer, name, date and a 60 min duration.
                .submit(); // Saves the training.
        assertEquals(Messages.TRAINING_ADDED, trainingsPage.flashSuccess()); // Checks the training added message.
        assertTrue(trainingsPage.hasTraining(trainingName)); // Checks that the training appears in the list.
        assertEquals(trainingDate.toString(), trainingsPage.cell(trainingName, "date")); // Checks the training date.
        assertEquals(TestData.TYPE_YOGA, trainingsPage.cell(trainingName, "type")); // Checks that the type equals the trainer's specialization.
        assertEquals(trainer.fullName(), trainingsPage.cell(trainingName, "trainer")); // Checks the training's trainer.
        assertEquals(Messages.durationMinutes(60), trainingsPage.cell(trainingName, "duration")); // Checks the training duration.

        // Filter by a part of the trainer's name in another case
        String namePart = trainer.lastName().substring(2).toLowerCase();
        trainingsPage = trainingsPage.filter(namePart, null); // Filters the list by a part of the trainer's name.
        assertTrue(trainingsPage.hasTraining(trainingName)); // Checks that the training is found by a partial, case-insensitive name.
        assertEquals(namePart, trainingsPage.trainerNameFilter()); // Checks that the filter value is kept.

        // Filter by another type finds nothing
        trainingsPage = trainingsPage.filter("", TestData.TYPE_CARDIO); // Filters the list by another training type.
        assertFalse(trainingsPage.isTableDisplayed()); // Checks that the trainings table is empty.
        assertEquals(Messages.TRAININGS_NO_MATCH, trainingsPage.emptyState()); // Checks the "no trainings match the filters" message.
        assertEquals(TestData.TYPE_CARDIO, trainingsPage.selectedTrainingType()); // Checks that the selected type is kept in the filter.

        // The trainer sees the training and the trainee
        trainingsPage.logout(); // Logs out as the trainee.
        TrainerProfilePage trainerProfile = accountFlows.loginAsTrainer(trainer); // Logs in as the trainer.
        assertTrue(trainerProfile.hasTrainee(trainee.username())); // Checks that the trainee is in the "My trainees" table.
        assertEquals(trainee.fullName(), trainerProfile.traineeCell(trainee.username(), "name")); // Checks the trainee's name in the trainer profile.
        TrainerTrainingsPage trainerTrainings = trainerProfile.goToTrainings(); // Opens the trainer's training list.
        assertTrue(trainerTrainings.hasTraining(trainingName)); // Checks that the trainer sees the training.
        assertEquals(trainee.fullName(), trainerTrainings.cell(trainingName, "trainee")); // Checks the training's trainee.
        assertEquals(TestData.TYPE_YOGA, trainerTrainings.cell(trainingName, "type")); // Checks the training type on the trainer's side.
    }

    @Test
    void trainingLifecycle_editThenCancel_removesTrainingForBothSides() {
        // Arrange
        PlannedTraining training = trainingFlows.createPlannedTraining(TestData.TYPE_YOGA); // Creates a trainer, a trainee and a future training.
        String newName = TestData.trainingName();
        LocalDate newDate = TestData.futureDate(10);
        int newDuration = 90;

        // The details show the created training as planned
        TraineeTrainingsPage trainingsPage = TraineeTrainingsPage.open(driver, wait); // Opens the trainee's training list.
        long trainingId = trainingsPage.trainingId(training.name()); // Remembers the training id from the table row.
        TrainingDetailsPage details = trainingsPage.openDetails(training.name()); // Opens the details via the link on the name.
        assertEquals(Messages.TRAINING_PLANNED, details.statusBadgeText()); // Checks the Planned status.
        assertEquals(training.name(), details.trainingName()); // Checks the training name.
        assertEquals(training.date().toString(), details.trainingDate()); // Checks the training date.
        assertEquals(training.type(), details.trainingType()); // Checks the training type.
        assertEquals(training.trainer().fullName(), details.trainer()); // Checks the trainer.
        assertEquals(training.trainee().fullName(), details.trainee()); // Checks the trainee.
        assertEquals(Messages.durationMinutes(training.durationMinutes()), details.duration()); // Checks the duration.
        assertTrue(details.isEditAvailable()); // Checks that editing is available for a planned training.
        assertTrue(details.isCancelAvailable()); // Checks that cancelling is available for a planned training.

        // Edit the name, date and duration
        details = details.edit() // Opens the edit form.
                .changeName(newName) // Changes the name.
                .changeDate(newDate) // Moves the training to another date.
                .changeDuration(String.valueOf(newDuration)) // Changes the duration.
                .save(); // Saves the changes.
        assertEquals(Messages.TRAINING_UPDATED, details.flashSuccess()); // Checks the update message.
        assertEquals(newName, details.trainingName()); // Checks the new name.
        assertEquals(newDate.toString(), details.trainingDate()); // Checks the new date.
        assertEquals(Messages.durationMinutes(newDuration), details.duration()); // Checks the new duration.
        assertEquals(training.trainer().fullName(), details.trainer()); // Checks that the trainer did not change.
        assertEquals(training.type(), details.trainingType()); // Checks that the type did not change.

        // The list shows the new values
        trainingsPage = details.backToTraineeTrainings(); // Returns to the training list.
        assertFalse(trainingsPage.hasTraining(training.name())); // Checks that the old name is no longer in the list.
        assertTrue(trainingsPage.hasTraining(newName)); // Checks that the training is shown with the new name.
        assertEquals(newDate.toString(), trainingsPage.cell(newName, "date")); // Checks the new date in the list.
        assertEquals(Messages.durationMinutes(newDuration), trainingsPage.cell(newName, "duration")); // Checks the new duration in the list.

        // "Keep training" on the cancel page keeps it
        TrainingCancelPage cancelPage = trainingsPage.openDetails(newName).cancelTraining(); // Opens the cancellation confirmation.
        assertEquals(Messages.trainingCancelWarning(newName, newDate), cancelPage.warning()); // Checks the warning with the name and date.
        details = cancelPage.keepTraining(); // Clicks "Keep training".
        assertEquals(newName, details.trainingName()); // Checks that the training is not deleted.

        // Confirm the cancellation
        trainingsPage = details.cancelTraining().confirmCancelAsTrainee(); // Cancels the training with confirmation.
        assertEquals(Messages.TRAINING_CANCELLED, trainingsPage.flashSuccess()); // Checks the cancellation message.
        assertFalse(trainingsPage.hasTraining(newName)); // Checks that the training is gone from the list.
        assertEquals(Messages.TRAINEE_NO_TRAININGS, trainingsPage.emptyState()); // Checks that the trainee has no trainings left.

        // The old details URL gives the 404 page
        ErrorPage notFound = ErrorPage.open(driver, wait, "/trainings/" + trainingId, ErrorPage.NOT_FOUND); // Opens the old details URL.
        assertEquals(Messages.ERROR_404, notFound.message()); // Checks the "not found" message.

        // The trainer no longer sees the training
        notFound.logout(); // Logs out as the trainee.
        TrainerTrainingsPage trainerTrainings = accountFlows.loginAsTrainer(training.trainer()).goToTrainings(); // Logs in as the trainer and opens their trainings.
        assertFalse(trainerTrainings.isTableDisplayed()); // Checks that the trainer has no trainings.
        assertEquals(Messages.TRAINER_NO_TRAININGS, trainerTrainings.emptyState()); // Checks that the cancelled training is gone for the trainer too.
    }
}
