package com.br.intellecti.dto.progress;

import java.time.LocalDateTime;
import java.util.UUID;

/** Visão do professor sobre o andamento de cada aluno em uma atribuição. */
public record StudentAssignmentProgressDTO(
        UUID assignmentStudentId,
        UUID studentId,
        String username,
        String firstName,
        String lastName,
        double percentage,
        boolean completed,
        LocalDateTime completedAt,
        Double grade
) {
}
