package com.br.intellecti.dto.activities;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record QuizSubmissionDTO(
        @NotEmpty(message = "Responda ao menos uma questão.")
        List<@Valid Answer> answers
) {
    public record Answer(
            @NotNull(message = "Questão inválida.") UUID questionId,
            String answer
    ) {
    }
}
