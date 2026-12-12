package org.example.flows;

import java.time.LocalDate;

public record PlannedTraining(
        String name,
        LocalDate date,
        int durationMinutes,
        String type,
        UserAccount trainer,
        UserAccount trainee) {
}
