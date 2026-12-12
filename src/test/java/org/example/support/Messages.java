package org.example.support;

public final class Messages {

    private Messages() {
    }

    // Roles shown in badge-role (authority without the ROLE_ prefix)
    public static final String ROLE_TRAINEE = "TRAINEE";
    public static final String ROLE_TRAINER = "TRAINER";

    // status.active / status.inactive
    public static final String STATUS_ACTIVE = "Active";
    public static final String STATUS_INACTIVE = "Inactive";

    // login.*
    public static final String LOGIN_INVALID = "Invalid username or password";
    public static final String LOGIN_LOGGED_OUT = "You have been logged out";

    // login.error.locked
    public static String loginLocked(long minutes) {
        return "Account is temporarily locked after 3 failed login attempts. Try again in " + minutes + " minute(s).";
    }

    public static final long LOCK_MINUTES = 5;

    // register.success.note
    public static final String REGISTER_SUCCESS_NOTE =
            "Remember your username. Log in with it and the password you have chosen.";

    // trainee.updated / trainee.status.changed / trainee.profile.inactiveNote
    public static final String PROFILE_UPDATED = "Profile updated";
    public static final String PROFILE_STATUS_CHANGED = "Profile status changed";
    public static final String TRAINEE_INACTIVE_NOTE =
            "Your profile is inactive. Activate it to change trainers or add trainings.";
    // trainee.profile.activate / trainee.profile.deactivate
    public static final String ACTIVATE = "Activate";
    public static final String DEACTIVATE = "Deactivate";

    // account.passwordChanged
    public static final String PASSWORD_CHANGED = "Password changed, please log in again";
    // UserService (WrongCurrentPasswordException, PasswordReuseException)
    public static final String CURRENT_PASSWORD_INCORRECT = "Current password is incorrect";
    public static final String NEW_PASSWORD_SAME_AS_CURRENT = "New password must differ from the current one";
    // ChangePasswordRequest
    public static final String NEW_PASSWORD_CONFIRMATION_MISMATCH = "Password confirmation does not match the new password";

    // trainee.trainers.saved / training.created / training.new.typeNote
    public static final String TRAINERS_SAVED = "Trainers saved";
    public static final String TRAINING_ADDED = "Training added";
    public static final String TRAINING_TYPE_NOTE = "The training type is the trainer's specialization.";
    // trainee.trainings.noMatch / trainer.trainings.none / trainer.profile.noTrainees
    public static final String TRAININGS_NO_MATCH = "No trainings match the filters.";
    public static final String TRAINER_NO_TRAININGS = "You have no trainings yet.";
    public static final String TRAINER_NO_TRAINEES = "No trainees have chosen you yet.";
    // trainee.trainings.none
    public static final String TRAINEE_NO_TRAININGS = "You have no trainings yet. Add one on the Add training page.";
    // training.updated / training.cancelled
    public static final String TRAINING_UPDATED = "Training updated";
    public static final String TRAINING_CANCELLED = "Training cancelled";

    // training.cancel.warning
    public static String trainingCancelWarning(String trainingName, java.time.LocalDate date) {
        return "The training \"" + trainingName + "\" on " + date + " will be permanently deleted.";
    }

    // trainee.deleted
    public static final String PROFILE_DELETED = "Profile deleted";

    // error.403.message / error.404.message
    public static final String ERROR_403 = "You do not have access to this page.";
    public static final String ERROR_404 = "The page or record you are looking for does not exist.";

    // training.status.planned / training.status.completed / training.edit.fixedNote / duration.minutes
    public static final String TRAINING_PLANNED = "Planned";
    public static final String TRAINING_COMPLETED = "Completed";
    public static final String TRAINING_FIXED_NOTE = "The trainer and the training type cannot be changed.";

    public static String durationMinutes(int minutes) {
        return minutes + " min";
    }

    // UpdateTrainingRequest / CreateTrainingRequest, ValidMinDaysInAdvance
    public static final String TRAINING_NAME_BLANK = "Training name cannot be blank";
    public static final String TRAINING_TOO_SOON = "Training must be planned at least 1 day in advance";
    public static final String DURATION_TOO_SHORT = "Training duration must be at least 20 minutes";
    public static final String DURATION_TOO_LONG = "Training duration cannot exceed 6 hours (360 minutes)";

    // FullName
    public static final String FIRST_NAME_BLANK = "First name cannot be blank";
    public static final String LAST_NAME_BLANK = "Last name cannot be blank";
    // ValidTraineeAge
    public static final String TRAINEE_TOO_YOUNG = "Trainee must be at least 14 years old";
    // PasswordValidator (ValidPassword, minLength = 8)
    public static final String PASSWORD_TOO_SHORT = "Password must be at least 8 characters long";
    // CreateTraineeRequest / CreateTrainerRequest
    public static final String PASSWORD_CONFIRMATION_MISMATCH = "Password confirmation does not match the password";
    // CreateTrainerRequest
    public static final String SPECIALIZATION_REQUIRED = "Choose a specialization";
}
