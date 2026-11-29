package com.br.intellecti.dto.activities;

import com.br.intellecti.dto.files.AttachmentDTO;
import com.br.intellecti.models.enums.ActivityType;
import com.br.intellecti.models.enums.SubmissionStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record SubmissionDTO(
        UUID id,
        UUID activityId,
        String activityTitle,
        ActivityType activityType,
        UUID studentId,
        String studentUsername,
        String studentName,
        String answerText,
        SubmissionStatus status,
        Integer score,
        Integer maxScore,
        String feedback,
        LocalDateTime submittedAt,
        LocalDateTime gradedAt,
        List<AttachmentDTO> attachments,
        List<AnswerResult> answers
) {
    public record AnswerResult(
            UUID questionId,
            String statement,
            String answer,
            boolean correct,
            int pointsEarned,
            String correctAnswer,
            String explanation
    ) {
    }
}
