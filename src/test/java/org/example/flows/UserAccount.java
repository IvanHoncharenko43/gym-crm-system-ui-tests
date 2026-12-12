package org.example.flows;

public record UserAccount(
        String firstName,
        String lastName,
        String username,
        String password) {

    public String fullName() {
        return firstName + " " + lastName;
    }
}
