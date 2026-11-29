package com.br.intellecti.dto.activities;

import java.time.LocalDate;
import java.util.List;

public record WeeklyReviewDTO(
        LocalDate weekStart,
        LocalDate weekEnd,
        int totalPoints,
        int earnedPoints,
        int pending,
        List<ActivityDTO> activities
) {
}
