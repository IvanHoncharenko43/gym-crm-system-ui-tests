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
import org.example.pages.BasePage;
import org.example.pages.ChangePasswordPage;
import org.example.pages.LoginPage;
import org.example.pages.TraineeDeletePage;
import org.example.pages.TraineeEditPage;
import org.example.pages.TraineeProfilePage;
import org.example.pages.TrainerProfilePage;
import org.example.pages.TrainerTrainingsPage;
import org.example.support.Messages;
import org.example.support.TestData;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfileTests extends BaseUiTest {

    private AccountFlows accountFlows;
    private TrainingFlows trainingFlows;

    @BeforeEach
    void setUpFlows() {
        accountFlows = new AccountFlows(driver, wait);
        trainingFlows = new TrainingFlows(driver, wait);
    }

    @Test
    void editTraineeProfile_validChanges_updatesProfileAndKeepsUsername() {
        // Arrange
        UserAccount trainee = accountFlows.registerTrainee(); // Registers a new trainee.
        TraineeProfilePage profile = accountFlows.loginAsTrainee(trainee); // Logs in as this trainee.
        String newLastName = TestData.lastName();
        String newAddress = "Lviv, Rynok square";

        // Act
        profile = profile.edit() // Opens the profile edit form.
                .changeLastName(newLastName) // Changes the last name.
                .changeAddress(newAddress) // Changes the address.
                .save(); // Saves the changes.

        // Assert
        assertEquals(Messages.PROFILE_UPDATED, profile.flashSuccess()); // Checks the successful update message.
        assertEquals(newLastName, profile.lastName()); // Checks that the last name is updated.
        assertEquals(newAddress, profile.address()); // Checks that the address is updated.
        assertEquals(trainee.firstName(), profile.firstName()); // Checks that the unchanged first name stays the same.
        assertEquals(trainee.username(), profile.username()); // Checks that the username does not change with the last name.
        assertEquals(trainee.username(), profile.currentUser()); // Checks that the user stays in the same session.
    }

    @Test
    void editTraineeProfile_blankLastName_showsErrorAndProfileUnchanged() {
        // Arrange
        UserAccount trainee = accountFlows.registerTrainee(); // Registers a new trainee.
        TraineeEditPage editPage = accountFlows.loginAsTrainee(trainee).edit(); // Logs in and opens the edit form.

        // Act
        editPage = editPage.changeLastName("").saveExpectingErrors(); // Clears the last name and tries to save.

        // Assert
        assertEquals(Messages.LAST_NAME_BLANK, editPage.fieldError("lastName")); // Checks the blank last name error.
        assertTrue(editPage.currentUrl().endsWith("/trainee/profile/edit")); // Checks that the user stays on the edit form.
        assertEquals(trainee.firstName(), editPage.inputValue("firstName")); // Checks that the first name is kept in the form.
        assertEquals(trainee.username(), editPage.username()); // Checks that the form shows the unchanged username.
        TraineeProfilePage profile = editPage.cancel(); // Cancels editing.
        assertEquals(trainee.lastName(), profile.lastName()); // Checks that the profile keeps the old last name.
        assertFalse(profile.isFlashSuccessDisplayed()); // Checks that no update message is shown.
    }

    @Test
    void toggleTraineeStatus_deactivate_disablesTrainingActions() {
        // Arrange
        UserAccount trainee = accountFlows.registerTrainee(); // Registers a new trainee.
        TraineeProfilePage profile = accountFlows.loginAsTrainee(trainee); // Logs in as this trainee.

        // Act
        profile = profile.toggleStatus(); // Deactivates the trainee profile.

        // Assert
        assertEquals(Messages.PROFILE_STATUS_CHANGED, profile.flashSuccess()); // Checks the status change message.
        assertEquals(Messages.STATUS_INACTIVE, profile.statusBadgeText()); // Checks that the status changed to Inactive.
        assertEquals(Messages.TRAINEE_INACTIVE_NOTE, profile.inactiveNote()); // Checks the inactive profile warning text.
        assertFalse(profile.isManageTrainersEnabled()); // Checks that the manage trainers button is disabled.
        assertFalse(profile.isAddTrainingEnabled()); // Checks that the add training button is disabled.
        assertEquals(Messages.ACTIVATE, profile.toggleStatusLabel()); // Checks that the button now offers to activate the profile.

        profile = profile.toggleStatus(); // Activates the profile again.
        assertEquals(Messages.STATUS_ACTIVE, profile.statusBadgeText()); // Checks that the status is back to Active.
        assertFalse(profile.isInactiveNoteDisplayed()); // Checks that the warning is gone.
        assertTrue(profile.isManageTrainersEnabled()); // Checks that managing trainers is available again.
        assertTrue(profile.isAddTrainingEnabled()); // Checks that adding a training is available again.
        assertEquals(Messages.DEACTIVATE, profile.toggleStatusLabel()); // Checks that the button offers to deactivate again.
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidPasswordChanges")
    void changePassword_invalidInput_showsFieldError(String caseName, String currentPassword, String newPassword,
                                                      String confirmPassword, String field, String expectedError) {
        // Arrange
        UserAccount trainee = accountFlows.registerTrainee(); // Registers a new trainee.
        ChangePasswordPage changePasswordPage = accountFlows.loginAsTrainee(trainee).goToChangePassword(); // Logs in and opens the password change from the navbar.

        // Act
        changePasswordPage = changePasswordPage
                .fill(currentPassword, newPassword, confirmPassword) // Fills in the form with one invalid value.
                .submitExpectingErrors(); // Submits the password change form.

        // Assert
        assertEquals(expectedError, changePasswordPage.fieldError(field)); // Checks the error text under the expected field.
        assertTrue(changePasswordPage.currentUrl().endsWith("/account/password")); // Checks that the user stays on the password change page.
        assertEquals(trainee.username(), changePasswordPage.currentUser()); // Checks that the session is not ended.
        assertEquals("", changePasswordPage.inputValue("currentPassword")); // Checks that the password fields are not refilled.
        LoginPage loginPage = changePasswordPage.logout(); // Logs out.
        assertEquals(Messages.LOGIN_LOGGED_OUT, loginPage.flashInfo()); // Checks the logout message.
        TraineeProfilePage profile = loginPage.loginAsTrainee(trainee.username(), trainee.password()); // Logs in with the old password.
        assertEquals(trainee.username(), profile.username()); // Checks that the old password still works.
    }

    static Stream<Arguments> invalidPasswordChanges() {
        String valid = TestData.VALID_PASSWORD;
        String fresh = TestData.NEW_PASSWORD;
        return Stream.of(
                Arguments.of("wrong current password", TestData.WRONG_PASSWORD, fresh, fresh,
                        "currentPassword", Messages.CURRENT_PASSWORD_INCORRECT),
                Arguments.of("confirmation mismatch", valid, fresh, TestData.WRONG_PASSWORD,
                        "confirmPassword", Messages.NEW_PASSWORD_CONFIRMATION_MISMATCH),
                Arguments.of("too short new password", valid, TestData.SHORT_PASSWORD, TestData.SHORT_PASSWORD,
                        "newPassword", Messages.PASSWORD_TOO_SHORT),
                Arguments.of("new password equals current", valid, valid, valid,
                        "newPassword", Messages.NEW_PASSWORD_SAME_AS_CURRENT));
    }

    @Test
    void accountLifecycle_changePassword_onlyNewPasswordWorks() {
        // Arrange
        UserAccount trainee = accountFlows.registerTrainee(); // Registers a new trainee with the initial password.

        // Log in with the initial password
        TraineeProfilePage profile = accountFlows.loginAsTrainee(trainee); // Logs in with the initial password.
        assertEquals(trainee.username(), profile.currentUser()); // Checks that the user is logged in.

        // Change the password
        LoginPage loginPage = profile.goToChangePassword() // Opens the password change from the navbar.
                .fill(trainee.password(), TestData.NEW_PASSWORD, TestData.NEW_PASSWORD) // Enters the current and the new password.
                .submit(); // Saves the new password.
        assertEquals(Messages.PASSWORD_CHANGED, loginPage.flashInfo()); // Checks the password changed message.
        assertFalse(loginPage.isLoggedIn()); // Checks that the session is ended.

        // The old session no longer opens protected pages
        driver.get(BasePage.url("/trainee/profile")); // Tries to open the profile without logging in.
        loginPage = new LoginPage(driver, wait);
        assertTrue(loginPage.currentUrl().endsWith("/login")); // Checks the redirect to the login page.

        // The old password is rejected
        loginPage = loginPage.loginExpectingError(trainee.username(), trainee.password()); // Logs in with the old password.
        assertEquals(Messages.LOGIN_INVALID, loginPage.formError()); // Checks that the old password no longer works.
        assertEquals(trainee.username(), loginPage.usernameValue()); // Checks that the username is kept in the form.

        // The new password works
        profile = loginPage.loginAsTrainee(trainee.username(), TestData.NEW_PASSWORD); // Logs in with the new password.
        assertEquals(trainee.username(), profile.currentUser()); // Checks that the navbar shows the same user.
        assertEquals(trainee.username(), profile.username()); // Checks that this trainee's profile is open.

        // Log out
        loginPage = profile.logout(); // Logs out.
        assertEquals(Messages.LOGIN_LOGGED_OUT, loginPage.flashInfo()); // Checks the logout message.
    }

    @Test
    void deleteTrainee_withTraining_cascadesAndLogsOut() {
        // Arrange
        PlannedTraining training = trainingFlows.createPlannedTraining(TestData.TYPE_STRENGTH); // Creates a trainer, a trainee and one future training.
        TraineeProfilePage profile = TraineeProfilePage.open(driver, wait); // Opens the trainee profile.

        // The confirmation page shows the number of trainings to delete
        TraineeDeletePage deletePage = profile.goToDelete(); // Opens the profile deletion confirmation.
        assertEquals("1", deletePage.trainingsCount()); // Checks that one training will be deleted.
        assertTrue(deletePage.warning().contains("1")); // Checks that the warning shows the number of trainings.

        // Cancelling keeps the profile
        profile = deletePage.keepProfile(); // Cancels the deletion.
        assertEquals(training.trainee().username(), profile.username()); // Checks that the profile is still there.

        // Confirming deletes the profile and logs out
        LoginPage loginPage = profile.goToDelete().confirmDelete(); // Deletes the profile with confirmation.
        assertEquals(Messages.PROFILE_DELETED, loginPage.flashInfo()); // Checks the profile deleted message.
        assertFalse(loginPage.isLoggedIn()); // Checks that the user is logged out.

        // The deleted credentials no longer work
        loginPage = loginPage.loginExpectingError(training.trainee().username(), training.trainee().password()); // Logs in with the deleted trainee's credentials.
        assertEquals(Messages.LOGIN_INVALID, loginPage.formError()); // Checks that the login is rejected.

        // The trainer no longer sees the trainee or the training
        TrainerProfilePage trainerProfile = loginPage.loginAsTrainer(training.trainer().username(), training.trainer().password()); // Logs in as the trainer.
        assertFalse(trainerProfile.hasTrainee(training.trainee().username())); // Checks that the trainee is gone from the trainer profile.
        assertEquals(Messages.TRAINER_NO_TRAINEES, trainerProfile.traineesEmptyState()); // Checks that the trainer has no trainees left.
        TrainerTrainingsPage trainerTrainings = trainerProfile.goToTrainings(); // Opens the trainer's training list.
        assertFalse(trainerTrainings.isTableDisplayed()); // Checks that the trainings table is empty.
        assertEquals(Messages.TRAINER_NO_TRAININGS, trainerTrainings.emptyState()); // Checks that the training was deleted in cascade.
    }
}
