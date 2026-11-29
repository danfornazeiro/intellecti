package com.br.intellecti.dto.progress;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record AssignmentProgressDTO(
        UUID assignmentStudentId,
        double percentage,
        boolean completed,
        LocalDateTime completedAt,
        int totalContents,
        int completedContents,
        int points,
        List<ContentProgressDTO> contents
) {
}
