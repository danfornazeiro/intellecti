package com.br.intellecti.dto.progress;

public record AnswerResultDTO(
        boolean correct,
        String correctAnswer,
        String explanation,
        int pointsEarned,
        AssignmentProgressDTO progress
) {
}
