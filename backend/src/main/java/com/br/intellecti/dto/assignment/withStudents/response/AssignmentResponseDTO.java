package com.br.intellecti.dto.assignment.withStudents.response;

import com.br.intellecti.models.enums.AssignmentStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record AssignmentResponseDTO(
        UUID id,
        String studyPlanTitle,
        LocalDate availableAt,
        LocalDate dueDate,
        List<String> studentsId,
        UUID studyPlanId,
        AssignmentStatus status
) {
}
