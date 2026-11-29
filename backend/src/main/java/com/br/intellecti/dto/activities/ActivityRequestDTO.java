package com.br.intellecti.dto.activities;

import com.br.intellecti.models.enums.ActivityStatus;
import com.br.intellecti.models.enums.ActivityType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ActivityRequestDTO(
        @NotNull(message = "Escolha o tipo da atividade.")
        ActivityType type,
        @NotBlank(message = "Informe o título da atividade.")
        @Size(max = 255, message = "Título muito longo.")
        String title,
        String instructions,
        String content,
        @Size(max = 1000, message = "Link muito longo.")
        String externalUrl,
        @Min(value = 0, message = "A pontuação não pode ser negativa.")
        @Max(value = 1000, message = "Pontuação muito alta.")
        Integer points,
        LocalDate availableAt,
        LocalDate dueDate,
        Boolean weeklyReview,
        ActivityStatus status,
        Integer orderIndex
) {
}
