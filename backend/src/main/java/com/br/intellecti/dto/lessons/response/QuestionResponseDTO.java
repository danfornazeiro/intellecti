package com.br.intellecti.dto.lessons.response;

import java.util.UUID;

/** Para o aluno, correctAnswer e explanation chegam nulos (só são revelados ao responder). */
public record QuestionResponseDTO(
        UUID id,
        String statement,
        String correctAnswer,
        String explanation,
        Integer points
) {
}
