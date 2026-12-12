package org.example.support;

import java.time.LocalDate;

public record TraineeForm(
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String address,
        String password,
        String confirmPassword) {

    public static TraineeForm valid() {
        return new TraineeForm(TestData.firstName(), TestData.lastName(), TestData.birthDate(), TestData.address(),
                TestData.VALID_PASSWORD, TestData.VALID_PASSWORD);
    }

    public TraineeForm withFirstName(String value) {
        return new TraineeForm(value, lastName, dateOfBirth, address, password, confirmPassword);
    }

    public TraineeForm withLastName(String value) {
        return new TraineeForm(firstName, value, dateOfBirth, address, password, confirmPassword);
    }

    public TraineeForm withDateOfBirth(LocalDate value) {
        return new TraineeForm(firstName, lastName, value, address, password, confirmPassword);
    }

    public TraineeForm withAddress(String value) {
        return new TraineeForm(firstName, lastName, dateOfBirth, value, password, confirmPassword);
    }

    public TraineeForm withPasswords(String newPassword, String newConfirmPassword) {
        return new TraineeForm(firstName, lastName, dateOfBirth, address, newPassword, newConfirmPassword);
    }
}
