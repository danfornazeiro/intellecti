package com.br.intellecti.dto.assignment.withStudents.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record AssignmentRequestDTO(
        @NotNull(message = "Selecione o plano de estudo.")
        UUID studyPlanId,
        @NotNull(message = "Informe a data de início.")
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate availableAt,
        @NotNull(message = "Informe o prazo final.")
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate dueDate,
        @NotEmpty(message = "Selecione ao menos um aluno.")
        List<UUID> students
) {
}
