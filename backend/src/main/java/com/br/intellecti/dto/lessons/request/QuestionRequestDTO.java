package com.br.intellecti.dto.lessons.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record QuestionRequestDTO(
        @NotBlank(message = "Informe a pergunta.")
        String statement,
        @NotBlank(message = "Informe a resposta correta.")
        String correctAnswer,
        String explanation,
        @NotNull(message = "Informe a pontuação.")
        @Min(value = 0, message = "A pontuação não pode ser negativa.")
        @Max(value = 1000, message = "Pontuação muito alta.")
        Integer points
) {
}
