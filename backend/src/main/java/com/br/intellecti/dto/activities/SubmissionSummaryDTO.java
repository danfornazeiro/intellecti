package com.br.intellecti.dto.activities;

import com.br.intellecti.models.enums.SubmissionStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record SubmissionSummaryDTO(
        UUID id,
        SubmissionStatus status,
        Integer score,
        Integer maxScore,
        LocalDateTime submittedAt
) {
}
