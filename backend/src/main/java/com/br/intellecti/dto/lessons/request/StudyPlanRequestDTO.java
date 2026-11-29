package com.br.intellecti.dto.lessons.request;

import com.br.intellecti.models.enums.StudyPlanStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudyPlanRequestDTO(
        @NotBlank(message = "Informe o título do plano.")
        @Size(max = 255, message = "Título muito longo.")
        String title,
        @NotNull(message = "Informe a descrição do plano.")
        String description,
        @NotNull(message = "Informe o status do plano.")
        StudyPlanStatus studyPlanStatus
) {
}
