package com.br.intellecti.dto.progress;

import jakarta.validation.constraints.NotBlank;

public record AnswerRequestDTO(
        @NotBlank(message = "Escreva a sua resposta.")
        String answer
) {
}
