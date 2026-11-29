package com.br.intellecti.dto.teacher;

import com.br.intellecti.dto.activities.PointsDTO;
import com.br.intellecti.dto.activities.SubmissionDTO;
import com.br.intellecti.dto.student.StudentResponseGetAllDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Visão do professor sobre um aluno: dados, pontos, atribuições e entregas nas atividades dele. */
public record StudentDetailDTO(
        StudentResponseGetAllDTO student,
        PointsDTO points,
        List<AssignmentRow> assignments,
        List<SubmissionDTO> submissions
) {
    public record AssignmentRow(UUID assignmentStudentId, String studyPlanTitle, LocalDate dueDate,
                                double percentage, boolean completed, Double grade) {
    }
}
