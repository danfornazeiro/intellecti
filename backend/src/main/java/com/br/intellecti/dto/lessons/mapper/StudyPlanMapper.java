package com.br.intellecti.dto.lessons.mapper;

import com.br.intellecti.dto.lessons.response.ContentResponseDTO;
import com.br.intellecti.dto.lessons.response.DayResponseDTO;
import com.br.intellecti.dto.lessons.response.QuestionResponseDTO;
import com.br.intellecti.dto.lessons.response.StudyPlanResponseDTO;
import com.br.intellecti.dto.lessons.response.TeacherSimpleDTO;
import com.br.intellecti.models.lessons.Contents;
import com.br.intellecti.models.lessons.Days;
import com.br.intellecti.models.lessons.Question;
import com.br.intellecti.models.lessons.StudyPlans;
import org.springframework.stereotype.Component;

@Component
public class StudyPlanMapper {

    /** Visão do professor: inclui o gabarito das questões. */
    public StudyPlanResponseDTO toDTO(StudyPlans studyPlan) {
        return toDTO(studyPlan, true);
    }

    /** Visão do aluno: esconde resposta correta e explicação das questões. */
    public StudyPlanResponseDTO toStudentDTO(StudyPlans studyPlan) {
        return toDTO(studyPlan, false);
    }

    private StudyPlanResponseDTO toDTO(StudyPlans studyPlan, boolean includeAnswers) {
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
                        .map(day -> toDayDTO(day, includeAnswers))
                        .toList()
        );
    }

    private DayResponseDTO toDayDTO(Days day, boolean includeAnswers) {
        return new DayResponseDTO(
                day.getId(),
                day.getNumber(),
                day.getTitle(),
                day.getDescription(),
                day.getContents().stream()
                        .map(content -> toContentDTO(content, includeAnswers))
                        .toList()
        );
    }

    private ContentResponseDTO toContentDTO(Contents content, boolean includeAnswers) {
        return new ContentResponseDTO(
                content.getId(),
                content.getTitle(),
                content.getContent(),
                content.getOrderIndex(),
                toQuestionDTO(content.getQuestion(), includeAnswers)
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
