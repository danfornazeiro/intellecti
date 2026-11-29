package com.br.intellecti.dto.activities;

import java.util.UUID;

/** Pontuação de um aluno: atividades corrigidas + notas das atribuições de planos de estudo. */
public record PointsDTO(
        UUID studentId,
        String username,
        String firstName,
        String lastName,
        int totalPoints,
        int activityPoints,
        int weeklyReviewPoints,
        int assignmentPoints,
        long gradedActivities,
        int streak,
        int rank
) {
}
