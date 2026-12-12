package org.example.support;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

public final class TestData {

    public static final String VALID_PASSWORD = "Passw0rd!";
    public static final String NEW_PASSWORD = "N3wSecret#";
    public static final String SHORT_PASSWORD = "Ab1!";
    public static final String WRONG_PASSWORD = "Wr0ngPass!";

    public static final String TYPE_YOGA = "YOGA";
    public static final String TYPE_STRENGTH = "STRENGTH";
    public static final String TYPE_CARDIO = "CARDIO";

    private static final String LETTERS = "abcdefghijklmnopqrstuvwxyz";

    private TestData() {
    }

    public static String firstName() {
        return "Ivan" + randomLetters(6);
    }

    public static String lastName() {
        return "Test" + randomLetters(8);
    }

    public static String address() {
        return "Kyiv, Khreshchatyk street";
    }

    public static String trainingName() {
        return "Session " + randomLetters(8);
    }

    public static LocalDate birthDate() {
        return LocalDate.now().minusYears(25).minusDays(10);
    }

    public static LocalDate futureDate(int daysAhead) {
        return LocalDate.now().plusDays(daysAhead);
    }

    public static String unknownUsername() {
        return firstName() + "." + lastName();
    }

    public static String randomLetters(int length) {
        StringBuilder letters = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            letters.append(LETTERS.charAt(ThreadLocalRandom.current().nextInt(LETTERS.length())));
        }
        return letters.toString();
    }
}
