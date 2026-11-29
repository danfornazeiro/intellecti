package com.br.intellecti.dto.activities;

import com.br.intellecti.dto.files.AttachmentDTO;
import com.br.intellecti.models.enums.ActivityCategory;
import com.br.intellecti.models.enums.ActivityStatus;
import com.br.intellecti.models.enums.ActivityType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ActivityDTO(
        UUID id,
        UUID topicId,
        String topicTitle,
        ActivityCategory category,
        ActivityType type,
        String title,
        String instructions,
        String content,
        String externalUrl,
        /** URL pronta para iframe (YouTube, Vimeo ou Wordwall embed), quando reconhecida. */
        String embedUrl,
        Integer points,
        /** Pontuação máxima: soma das questões (quiz/teste) ou o valor da atividade. */
        int maxScore,
        LocalDate availableAt,
        LocalDate dueDate,
        boolean weeklyReview,
        ActivityStatus status,
        Integer orderIndex,
        /** Para o aluno: ainda não chegou a data de início. */
        boolean locked,
        /** Prazo final já passou. */
        boolean closed,
        List<AttachmentDTO> attachments,
        List<ActivityQuestionDTO> questions,
        /** Entrega do aluno logado (somente na visão do aluno). */
        SubmissionSummaryDTO mySubmission,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
