package com.br.intellecti.dto.activities;

import com.br.intellecti.models.enums.ActivityAudience;
import com.br.intellecti.models.enums.ActivityCategory;
import com.br.intellecti.models.enums.ActivityType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Pasta de tema. {@code activities} só vem preenchida no detalhe. */
public record TopicDTO(
        UUID id,
        ActivityCategory category,
        String title,
        String description,
        ActivityAudience audience,
        String teacherUsername,
        int activityCount,
        Map<ActivityType, Long> countByType,
        LocalDateTime updatedAt,
        List<ActivityDTO> activities
) {
}
