package org.example.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.example.base.BaseUiTest;
import org.example.flows.AccountFlows;
import org.example.flows.UserAccount;
import org.example.pages.BasePage;
import org.example.pages.ErrorPage;
import org.example.pages.LoginPage;
import org.example.pages.RegisterTraineePage;
import org.example.pages.RegisterTrainerPage;
import org.example.pages.RegistrationSuccessPage;
import org.example.pages.TraineeProfilePage;
import org.example.pages.TrainerProfilePage;
import org.example.support.Messages;
import org.example.support.TestData;
import org.example.support.TraineeForm;

import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationTests extends BaseUiTest {

    private AccountFlows accountFlows;

    @BeforeEach
    void setUpFlows() {
        accountFlows = new AccountFlows(driver, wait);
    }

    @Test
    void login_validCredentials_opensProfileWithCurrentUser() {
        // Arrange
        UserAccount trainee = accountFlows.registerTrainee(); // Registers a new trainee through the UI.
        LoginPage loginPage = LoginPage.open(driver, wait); // Opens the login page.

        // Act
        TraineeProfilePage profile = loginPage.loginAsTrainee(trainee.username(), trainee.password()); // Logs in with valid credentials.

        // Assert
        assertEquals(trainee.username(), profile.currentUser()); // Checks that the navbar shows the current user.
        assertEquals(Messages.ROLE_TRAINEE, profile.role()); // Checks that the navbar role is TRAINEE.
        assertEquals(trainee.username(), profile.username()); // Checks that the profile belongs to the registered user.
        assertEquals(trainee.firstName(), profile.firstName()); // Checks that the first name matches the entered one.
        assertEquals(trainee.lastName(), profile.lastName()); // Checks that the last name matches the entered one.
        assertEquals(Messages.STATUS_ACTIVE, profile.statusBadgeText()); // Checks that the new profile is active.
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(InvalidLogin.class)
    void login_invalidCredentials_showsErrorAndStaysOnLogin(InvalidLogin invalidLogin) {
        // Arrange
        String username = switch (invalidLogin) {
            case WRONG_PASSWORD -> accountFlows.registerTrainee().username(); // Registers a trainee to enter a wrong password for.
            case UNKNOWN_USER -> TestData.unknownUsername(); // Takes a username that does not exist.
            case BLANK_FIELDS -> ""; // Leaves the username blank.
        };
        String password = invalidLogin == InvalidLogin.BLANK_FIELDS ? "" : TestData.WRONG_PASSWORD;
        LoginPage loginPage = LoginPage.open(driver, wait); // Opens the login page.

        // Act
        loginPage = loginPage.loginExpectingError(username, password); // Submits the form with invalid credentials.

        // Assert
        assertEquals(Messages.LOGIN_INVALID, loginPage.formError()); // Checks the generic login error text.
        assertTrue(loginPage.currentUrl().contains("/login?error")); // Checks that the user stays on the login page with the error flag.
        assertFalse(loginPage.isLoggedIn()); // Checks that the user is not authenticated.
        assertEquals(username, loginPage.usernameValue()); // Checks that the entered username is kept in the form.
        assertEquals("", loginPage.passwordValue()); // Checks that the password is not refilled.
    }

    enum InvalidLogin {
        WRONG_PASSWORD("wrong password"),
        UNKNOWN_USER("unknown user"),
        BLANK_FIELDS("blank fields");

        private final String description;

        InvalidLogin(String description) {
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @Test
    void registerTrainee_validData_showsGeneratedUsername() {
        // Arrange
        TraineeForm form = TraineeForm.valid(); // Prepares valid data with unique names.
        RegisterTraineePage registerPage = RegisterTraineePage.open(driver, wait).fill(form); // Fills in all registration form fields.

        // Act
        RegistrationSuccessPage success = registerPage.submit(); // Submits the registration form.

        // Assert
        assertEquals(form.firstName() + "." + form.lastName(), success.username()); // Checks that the username is generated as First.Last.
        assertEquals(Messages.REGISTER_SUCCESS_NOTE, success.note()); // Checks the hint to remember the username.
        assertFalse(success.isLoggedIn()); // Checks that registration does not log the user in.
        LoginPage loginPage = success.goToLogin(); // Goes to the login page with the "Go to login" button.
        assertTrue(loginPage.currentUrl().endsWith("/login")); // Checks that the login page is open.
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidTraineeFields")
    void registerTrainee_invalidField_showsFieldErrorAndKeepsValues(String caseName, String field, String expectedError,
                                                                    UnaryOperator<TraineeForm> breakField) {
        // Arrange
        TraineeForm form = breakField.apply(TraineeForm.valid()); // Prepares valid data with one invalid field.
        RegisterTraineePage registerPage = RegisterTraineePage.open(driver, wait).fill(form); // Fills in the registration form.

        // Act
        registerPage = registerPage.submitExpectingErrors(); // Submits a form that fails validation.

        // Assert
        assertEquals(expectedError, registerPage.fieldError(field)); // Checks the error text under the invalid field.
        assertTrue(registerPage.currentUrl().endsWith("/register/trainee")); // Checks that the user stays on the registration form.
        assertEquals(form.firstName(), registerPage.inputValue("firstName")); // Checks that the first name is kept in the form.
        assertEquals(form.lastName(), registerPage.inputValue("lastName")); // Checks that the last name is kept in the form.
        assertEquals(form.dateOfBirth().toString(), registerPage.inputValue("dateOfBirth")); // Checks that the date of birth is kept.
        assertEquals(form.address(), registerPage.inputValue("address")); // Checks that the address is kept.
        assertEquals("", registerPage.inputValue("password")); // Checks that the password is cleared.
        assertEquals("", registerPage.inputValue("confirmPassword")); // Checks that the password confirmation is cleared.
    }

    static Stream<Arguments> invalidTraineeFields() {
        return Stream.of(
                Arguments.of("blank first name", "firstName", Messages.FIRST_NAME_BLANK,
                        (UnaryOperator<TraineeForm>) form -> form.withFirstName("")),
                Arguments.of("blank last name", "lastName", Messages.LAST_NAME_BLANK,
                        (UnaryOperator<TraineeForm>) form -> form.withLastName("")),
                Arguments.of("future date of birth", "dateOfBirth", Messages.TRAINEE_TOO_YOUNG,
                        (UnaryOperator<TraineeForm>) form -> form.withDateOfBirth(TestData.futureDate(30))),
                Arguments.of("password confirmation mismatch", "confirmPassword", Messages.PASSWORD_CONFIRMATION_MISMATCH,
                        (UnaryOperator<TraineeForm>) form -> form.withPasswords(TestData.VALID_PASSWORD, TestData.NEW_PASSWORD)),
                Arguments.of("too short password", "password", Messages.PASSWORD_TOO_SHORT,
                        (UnaryOperator<TraineeForm>) form -> form.withPasswords(TestData.SHORT_PASSWORD, TestData.SHORT_PASSWORD)));
    }

    @Test
    void registerTrainer_withoutSpecialization_showsError() {
        // Arrange
        String firstName = TestData.firstName();
        String lastName = TestData.lastName();
        RegisterTrainerPage registerPage = RegisterTrainerPage.open(driver, wait)
                .fill(firstName, lastName, null, TestData.VALID_PASSWORD, TestData.VALID_PASSWORD); // Fills in the form without a specialization.

        // Act
        registerPage = registerPage.submitExpectingErrors(); // Submits the trainer registration form.

        // Assert
        assertEquals(Messages.SPECIALIZATION_REQUIRED, registerPage.fieldError("specialization")); // Checks the required specialization error.
        assertEquals("", registerPage.selectedSpecialization()); // Checks that no specialization is selected.
        assertEquals(firstName, registerPage.inputValue("firstName")); // Checks that the first name is kept in the form.
        assertEquals(lastName, registerPage.inputValue("lastName")); // Checks that the last name is kept in the form.
        assertEquals("", registerPage.inputValue("password")); // Checks that the password is cleared.
    }

    @Test
    void registerTrainer_withSpecialization_profileShowsIt() {
        // Arrange
        String firstName = TestData.firstName();
        String lastName = TestData.lastName();
        RegisterTrainerPage registerPage = RegisterTrainerPage.open(driver, wait)
                .fill(firstName, lastName, TestData.TYPE_YOGA, TestData.VALID_PASSWORD, TestData.VALID_PASSWORD); // Fills in the form with the YOGA specialization.

        // Act
        String username = registerPage.submit().username(); // Registers the trainer and reads the generated username.
        TrainerProfilePage profile = LoginPage.open(driver, wait).loginAsTrainer(username, TestData.VALID_PASSWORD); // Logs in as the new trainer.

        // Assert
        assertEquals(firstName + "." + lastName, username); // Checks the format of the generated username.
        assertEquals(Messages.ROLE_TRAINER, profile.role()); // Checks that the navbar role is TRAINER.
        assertEquals(username, profile.username()); // Checks that the new trainer's profile is open.
        assertEquals(TestData.TYPE_YOGA, profile.specialization()); // Checks that the profile shows the selected specialization.
        assertEquals(Messages.STATUS_ACTIVE, profile.statusBadgeText()); // Checks that the new trainer is active.
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("errorUrls")
    void accessControl_forbiddenOrUnknownUrl_showsErrorPage(String caseName, String path, String errorPageTestId,
                                                            String expectedMessage) {
        // Arrange
        UserAccount trainee = accountFlows.registerTrainee(); // Registers a new trainee.
        accountFlows.loginAsTrainee(trainee); // Logs in as this trainee.

        // Act
        ErrorPage errorPage = ErrorPage.open(driver, wait, path, errorPageTestId); // Opens a URL the trainee has no access to.

        // Assert
        assertEquals(expectedMessage, errorPage.message()); // Checks the message on the error page.
        assertEquals(trainee.username(), errorPage.currentUser()); // Checks that the user session is kept.
        TraineeProfilePage profile = errorPage.backToHomeAsTrainee(); // Returns home with the "Back to home" link.
        assertEquals(trainee.username(), profile.username()); // Checks that the trainee's own profile is open.
    }

    static Stream<Arguments> errorUrls() {
        return Stream.of(
                Arguments.of("trainee opens a trainer page", "/trainer/profile", ErrorPage.FORBIDDEN, Messages.ERROR_403),
                Arguments.of("unknown URL", "/no-such-page", ErrorPage.NOT_FOUND, Messages.ERROR_404));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"/trainee/profile", "/trainer/profile", "/trainings/new"})
    void accessControl_anonymousUser_redirectedToLogin(String path) {
        // Arrange
        UserAccount trainee = accountFlows.registerTrainee(); // Registers a trainee without logging in.

        // Act
        driver.get(BasePage.url(path)); // Opens a protected page anonymously.
        LoginPage loginPage = new LoginPage(driver, wait);

        // Assert
        assertTrue(loginPage.currentUrl().endsWith("/login")); // Checks the redirect to the login page.
        assertFalse(loginPage.isLoggedIn()); // Checks that the user is not authenticated.
        TraineeProfilePage profile = loginPage.loginAsTrainee(trainee.username(), trainee.password()); // Logs in as the trainee.
        assertEquals(trainee.username(), profile.username()); // Checks that the user's own profile opens after login.
        assertEquals(Messages.ROLE_TRAINEE, profile.role()); // Checks the current user's role.
    }

    @Test
    void registerTwoTraineesWithSameName_secondGetsSerialNumber() {
        // Arrange
        TraineeForm first = TraineeForm.valid(); // Prepares the first trainee's data with a unique name.
        TraineeForm second = TraineeForm.valid()
                .withFirstName(first.firstName())
                .withLastName(first.lastName())
                .withAddress("Lviv, Rynok square"); // Prepares a second trainee with the same name but another address.
        String baseUsername = first.firstName() + "." + first.lastName();

        // the first trainee gets First.Last
        String firstUsername = RegisterTraineePage.open(driver, wait).fill(first).submit().username(); // Registers the first trainee.
        assertEquals(baseUsername, firstUsername); // Checks that the username has no serial number.

        // the second trainee with the same name gets First.Last1
        RegistrationSuccessPage success = RegisterTraineePage.open(driver, wait).fill(second).submit(); // Registers the second trainee with the same name.
        String secondUsername = success.username();
        assertEquals(baseUsername + "1", secondUsername); // Checks that serial number 1 is appended to the username.

        // refreshing the success page does not show the username again
        driver.navigate().refresh(); // Refreshes the registration success page.
        LoginPage loginPage = new LoginPage(driver, wait);
        assertTrue(loginPage.currentUrl().endsWith("/login")); // Checks that the refresh redirects to the login page.

        // The first trainee logs in to their own profile
        TraineeProfilePage profile = loginPage.loginAsTrainee(firstUsername, first.password()); // Logs in as the first trainee.
        assertEquals(firstUsername, profile.username()); // Checks the first trainee's username.
        assertEquals(first.address(), profile.address()); // Checks that the first trainee's profile is open.

        // the second trainee logs in to a different profile with the same name
        profile = profile.logout().loginAsTrainee(secondUsername, second.password()); // Logs out and logs in as the second trainee.
        assertEquals(secondUsername, profile.username()); // Checks the second trainee's username.
        assertEquals(second.address(), profile.address()); // Checks that the second trainee's profile is open.
        assertEquals(first.firstName(), profile.firstName()); // Checks that both trainees have the same first name.
        assertEquals(first.lastName(), profile.lastName()); // Checks that both trainees have the same last name.
        assertFalse(profile.isFlashErrorDisplayed()); // Checks that the login succeeded without errors.
    }

    @Test
    void bruteForce_threeFailedLogins_locksAccount() {
        // Arrange
        UserAccount trainee = accountFlows.registerTrainee(); // Registers a new trainee so the lock does not affect other tests.
        LoginPage loginPage = LoginPage.open(driver, wait); // Opens the login page.

        // Two failed logins are only reported as invalid credentials
        for (int attempt = 1; attempt <= 2; attempt++) {
            loginPage = loginPage.loginExpectingError(trainee.username(), TestData.WRONG_PASSWORD); // Logs in with a wrong password.
            assertEquals(Messages.LOGIN_INVALID, loginPage.formError()); // Checks that the account is not locked after 1-2 attempts.
        }

        // The correct password still works after two failures (boundary) and resets the counter
        TraineeProfilePage profile = loginPage.loginAsTrainee(trainee.username(), trainee.password()); // Logs in with the correct password.
        assertEquals(trainee.username(), profile.currentUser()); // Checks that the login succeeded.
        loginPage = profile.logout(); // Logs out.

        // Three consecutive failures lock the account
        for (int attempt = 1; attempt <= 2; attempt++) {
            loginPage = loginPage.loginExpectingError(trainee.username(), TestData.WRONG_PASSWORD); // Logs in with a wrong password.
            assertEquals(Messages.LOGIN_INVALID, loginPage.formError()); // Checks that the counter restarted after the successful login.
        }
        loginPage = loginPage.loginExpectingError(trainee.username(), TestData.WRONG_PASSWORD); // Makes the third consecutive wrong attempt.
        assertEquals(Messages.loginLocked(Messages.LOCK_MINUTES), loginPage.formError()); // Checks the lock message with the minutes.

        // The correct password is rejected while the account is locked
        loginPage = loginPage.loginExpectingError(trainee.username(), trainee.password()); // Logs in with the correct password during the lock.
        assertEquals(Messages.loginLocked(Messages.LOCK_MINUTES), loginPage.formError()); // Checks that the login is rejected because of the lock.
        assertFalse(loginPage.isLoggedIn()); // Checks that the user is not logged in.
        assertEquals(trainee.username(), loginPage.usernameValue()); // Checks that the username is kept in the form.
    }
}
