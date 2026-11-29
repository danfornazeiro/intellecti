package com.br.intellecti.service.activities;

import com.br.intellecti.dto.activities.ActivityMapper;
import com.br.intellecti.dto.activities.ActivityQuestionDTO;
import com.br.intellecti.dto.activities.QuestionRequestDTO;
import com.br.intellecti.exception.BadRequestException;
import com.br.intellecti.exception.ForbiddenException;
import com.br.intellecti.exception.NotFoundException;
import com.br.intellecti.models.activities.Activity;
import com.br.intellecti.models.activities.ActivityQuestion;
import com.br.intellecti.models.enums.QuestionType;
import com.br.intellecti.repository.ActivityQuestionRepository;
import com.br.intellecti.util.AnswerMatcher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** Questões dos quizzes e testes de conhecimento. */
@Service
public class ActivityQuestionService {

    private final ActivityLibraryService libraryService;
    private final ActivityQuestionRepository questionRepository;
    private final ActivityMapper mapper;

    public ActivityQuestionService(ActivityLibraryService libraryService, ActivityQuestionRepository questionRepository,
                                   ActivityMapper mapper) {
        this.libraryService = libraryService;
        this.questionRepository = questionRepository;
        this.mapper = mapper;
    }

    @Transactional
    public ActivityQuestionDTO addQuestion(UUID activityId, QuestionRequestDTO dto, String username) {
        Activity activity = libraryService.findOwnedActivity(activityId, username);
        if (!activity.getType().hasQuestions()) {
            throw new BadRequestException("Somente quiz e teste de conhecimento possuem questões.");
        }
        ActivityQuestion question = new ActivityQuestion();
        question.setActivity(activity);
        if (dto.orderIndex() == null) {
            question.setOrderIndex(activity.getQuestions().size() + 1);
        }
        apply(question, dto);
        activity.getQuestions().add(question);
        return mapper.toQuestionDTO(questionRepository.save(question), true);
    }

    @Transactional
    public ActivityQuestionDTO updateQuestion(UUID questionId, QuestionRequestDTO dto, String username) {
        ActivityQuestion question = findOwned(questionId, username);
        apply(question, dto);
        return mapper.toQuestionDTO(questionRepository.save(question), true);
    }

    @Transactional
    public void deleteQuestion(UUID questionId, String username) {
        ActivityQuestion question = findOwned(questionId, username);
        question.getActivity().getQuestions().remove(question);
        questionRepository.delete(question);
    }

    private ActivityQuestion findOwned(UUID questionId, String username) {
        ActivityQuestion question = questionRepository.findById(questionId)
                .orElseThrow(() -> new NotFoundException("Questão não encontrada."));
        if (!question.getActivity().getTopic().getTeacher().getUser().getUsername().equals(username)) {
            throw new ForbiddenException("Esta questão pertence a outro professor.");
        }
        return question;
    }

    static void apply(ActivityQuestion question, QuestionRequestDTO dto) {
        String correct = dto.correctAnswer().trim();
        List<String> options = dto.options() == null ? List.of()
                : dto.options().stream().filter(o -> o != null && !o.isBlank()).map(String::trim).toList();

        switch (dto.questionType()) {
            case MULTIPLE_CHOICE -> {
                if (options.size() < 2) {
                    throw new BadRequestException("Questões de múltipla escolha precisam de pelo menos 2 alternativas.");
                }
                final String expected = correct;
                if (options.stream().noneMatch(o -> AnswerMatcher.matches(o, expected))) {
                    throw new BadRequestException("A resposta correta precisa ser uma das alternativas.");
                }
            }
            case TRUE_FALSE -> {
                correct = parseTrueFalse(correct);
                options = List.of();
            }
            case SHORT_ANSWER -> options = List.of();
        }

        question.setStatement(dto.statement().trim());
        question.setQuestionType(dto.questionType());
        question.getOptions().clear();
        question.getOptions().addAll(options);
        question.setCorrectAnswer(correct);
        question.setExplanation(dto.explanation() == null || dto.explanation().isBlank() ? null : dto.explanation().trim());
        question.setPoints(dto.points());
        if (dto.orderIndex() != null) {
            question.setOrderIndex(dto.orderIndex());
        }
    }

    /** Aceita true/false, verdadeiro/falso, v/f. */
    static String parseTrueFalse(String value) {
        String normalized = AnswerMatcher.normalize(value).toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "true", "verdadeiro", "v", "t" -> "true";
            case "false", "falso", "f" -> "false";
            default -> throw new BadRequestException("Para verdadeiro/falso, a resposta correta deve ser true ou false.");
        };
    }

    static boolean isCorrect(ActivityQuestion question, String answer) {
        if (answer == null || answer.isBlank()) {
            return false;
        }
        if (question.getQuestionType() == QuestionType.TRUE_FALSE) {
            try {
                return parseTrueFalse(answer).equals(question.getCorrectAnswer());
            } catch (BadRequestException e) {
                return false;
            }
        }
        return AnswerMatcher.matches(answer, question.getCorrectAnswer());
    }
}
