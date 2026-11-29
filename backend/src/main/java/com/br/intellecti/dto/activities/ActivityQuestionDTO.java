package com.br.intellecti.dto.activities;

import com.br.intellecti.models.enums.QuestionType;

import java.util.List;
import java.util.UUID;

/** Para o aluno, correctAnswer e explanation chegam nulos. */
public record ActivityQuestionDTO(
        UUID id,
        String statement,
        QuestionType questionType,
        List<String> options,
        String correctAnswer,
        String explanation,
        Integer points,
        Integer orderIndex
) {
}
