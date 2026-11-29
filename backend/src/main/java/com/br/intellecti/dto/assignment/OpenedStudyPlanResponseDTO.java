package com.br.intellecti.dto.assignment;

import com.br.intellecti.dto.lessons.response.StudyPlanResponseDTO;
import com.br.intellecti.dto.progress.AssignmentProgressDTO;

import java.time.LocalDate;

public record OpenedStudyPlanResponseDTO(
        StudyPlanResponseDTO studyPlanResponseDTO,
        AssignmentProgressDTO progress,
        LocalDate availableAt,
        LocalDate dueDate
) {
}
