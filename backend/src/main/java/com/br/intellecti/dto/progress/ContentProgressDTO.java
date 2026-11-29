package com.br.intellecti.dto.progress;

import java.time.LocalDateTime;
import java.util.UUID;

public record ContentProgressDTO(
        UUID contentId,
        boolean completed,
        LocalDateTime completedAt,
        String answer,
        Boolean correct,
        Integer pointsEarned
) {
}
