package com.br.intellecti.dto.activities;

import com.br.intellecti.models.enums.QuestionType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record QuestionRequestDTO(
        @NotBlank(message = "Informe o enunciado da questão.")
        String statement,
        @NotNull(message = "Escolha o tipo da questão.")
        QuestionType questionType,
        List<String> options,
        @NotBlank(message = "Informe a resposta correta.")
        String correctAnswer,
        String explanation,
        @NotNull(message = "Informe a pontuação da questão.")
        @Min(value = 0, message = "A pontuação não pode ser negativa.")
        @Max(value = 1000, message = "Pontuação muito alta.")
        Integer points,
        Integer orderIndex
) {
}
