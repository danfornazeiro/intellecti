package com.br.intellecti.dto.lessons.mapper;

import com.br.intellecti.dto.files.AttachmentDTO;
import com.br.intellecti.dto.lessons.response.ContentResponseDTO;
import com.br.intellecti.dto.lessons.response.DayResponseDTO;
import com.br.intellecti.dto.lessons.response.QuestionResponseDTO;
import com.br.intellecti.dto.lessons.response.StudyPlanResponseDTO;
import com.br.intellecti.dto.lessons.response.TeacherSimpleDTO;
import com.br.intellecti.models.lessons.Contents;
import com.br.intellecti.models.lessons.Days;
import com.br.intellecti.models.lessons.Question;
import com.br.intellecti.models.lessons.StudyPlans;
import com.br.intellecti.service.files.FileStorageService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class StudyPlanMapper {

    private final FileStorageService fileStorageService;

    public StudyPlanMapper(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    /** Visão do professor: inclui o gabarito das questões. */
    public StudyPlanResponseDTO toDTO(StudyPlans studyPlan) {
        return toDTO(studyPlan, true);
    }

    /** Visão do aluno: esconde resposta correta e explicação das questões. */
    public StudyPlanResponseDTO toStudentDTO(StudyPlans studyPlan) {
        return toDTO(studyPlan, false);
    }

    private StudyPlanResponseDTO toDTO(StudyPlans studyPlan, boolean includeAnswers) {
        List<UUID> contentIds = studyPlan.getDays().stream()
                .flatMap(day -> day.getContents().stream())
                .map(Contents::getId)
                .toList();
        Map<UUID, List<AttachmentDTO>> attachments = fileStorageService.groupByContent(contentIds);
        return new StudyPlanResponseDTO(
                studyPlan.getId(),
                studyPlan.getTitle(),
                studyPlan.getDescription(),
                studyPlan.getStudyPlanStatus(),
                studyPlan.getCreatedAt(),
                studyPlan.getUpdatedAt(),
                new TeacherSimpleDTO(
                        studyPlan.getTeacher().getId(),
                        studyPlan.getTeacher().getUser().getUsername(),
                        studyPlan.getTeacher().getUser().getEmail()
                ),
                studyPlan.getDays()
                        .stream()
                        .map(day -> toDayDTO(day, includeAnswers, attachments))
                        .toList()
        );
    }

    private DayResponseDTO toDayDTO(Days day, boolean includeAnswers, Map<UUID, List<AttachmentDTO>> attachments) {
        return new DayResponseDTO(
                day.getId(),
                day.getNumber(),
                day.getTitle(),
                day.getDescription(),
                day.getContents().stream()
                        .map(content -> toContentDTO(content, includeAnswers,
                                attachments.getOrDefault(content.getId(), List.of())))
                        .toList()
        );
    }

    private ContentResponseDTO toContentDTO(Contents content, boolean includeAnswers, List<AttachmentDTO> attachments) {
        return new ContentResponseDTO(
                content.getId(),
                content.getTitle(),
                content.getContent(),
                content.getOrderIndex(),
                toQuestionDTO(content.getQuestion(), includeAnswers),
                attachments
        );
    }

    public QuestionResponseDTO toQuestionDTO(Question question, boolean includeAnswers) {
        if (question == null) {
            return null;
        }
        return new QuestionResponseDTO(
                question.getId(),
                question.getStatement(),
                includeAnswers ? question.getCorrectAnswer() : null,
                includeAnswers ? question.getExplanation() : null,
                question.getPoints()
        );
    }
}
