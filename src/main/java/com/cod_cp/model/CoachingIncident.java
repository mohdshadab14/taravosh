package com.cod_cp.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record CoachingIncident(
        String issueKey,
        String coachingRecipient,
        String coachingManager,
        OffsetDateTime created,
        OffsetDateTime updated,
        String statusName,
        String dclcaKey,
        OffsetDateTime notifiedDt,
        LocalDate dueDt,
        String l3Name,
        String l4Name
) {
}
