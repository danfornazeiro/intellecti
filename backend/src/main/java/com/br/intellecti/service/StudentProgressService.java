package com.br.intellecti.service;

import com.br.intellecti.dto.progress.AnswerRequestDTO;
import com.br.intellecti.dto.progress.AnswerResultDTO;
import com.br.intellecti.dto.progress.AssignmentProgressDTO;
import com.br.intellecti.dto.progress.ContentProgressDTO;
import com.br.intellecti.dto.progress.StudentAssignmentProgressDTO;
import com.br.intellecti.exception.BadRequestException;
import com.br.intellecti.exception.ForbiddenException;
import com.br.intellecti.exception.NotFoundException;
import com.br.intellecti.models.lessons.Assignment;
import com.br.intellecti.models.lessons.AssignmentStudent;
import com.br.intellecti.models.lessons.Contents;
import com.br.intellecti.models.lessons.Question;
import com.br.intellecti.models.lessons.StudentProgress;
import com.br.intellecti.repository.AssignmentRepository;
import com.br.intellecti.repository.AssignmentStudentRepository;
import com.br.intellecti.repository.ContentRepository;
import com.br.intellecti.repository.StudentProgressRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Progresso individual do aluno em uma atribuição: cada conteúdo concluído conta para o percentual,
 * e as questões de fixação respondidas corretamente somam pontos na nota da atribuição.
 */
@Service
public class StudentProgressService {

    private final AssignmentService assignmentService;
    private final AssignmentRepository assignmentRepository;
    private final AssignmentStudentRepository assignmentStudentRepository;
    private final ContentRepository contentRepository;
    private final StudentProgressRepository progressRepository;
    private final Clock clock;

    public StudentProgressService(AssignmentService assignmentService,
                                  AssignmentRepository assignmentRepository,
                                  AssignmentStudentRepository assignmentStudentRepository,
                                  ContentRepository contentRepository,
                                  StudentProgressRepository progressRepository,
                                  Clock clock) {
        this.assignmentService = assignmentService;
        this.assignmentRepository = assignmentRepository;
        this.assignmentStudentRepository = assignmentStudentRepository;
        this.contentRepository = contentRepository;
        this.progressRepository = progressRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public AssignmentProgressDTO getProgress(UUID assignmentStudentId, String username) {
        return toProgressDTO(assignmentService.findOwnedStudentAssignment(assignmentStudentId, username));
    }

    @Transactional
    public AssignmentProgressDTO setContentCompleted(UUID assignmentStudentId, UUID contentId, boolean completed,
                                                     String username) {
        AssignmentStudent assignmentStudent = assignmentService.findOwnedStudentAssignment(assignmentStudentId, username);
        Contents content = findContentOfAssignment(assignmentStudent, contentId);
        StudentProgress progress = findOrCreateProgress(assignmentStudent, content);
        progress.setCompleted(completed);
        progress.setCompletedAt(completed ? LocalDateTime.now(clock) : null);
        progressRepository.save(progress);
        recalculate(assignmentStudent);
        return toProgressDTO(assignmentStudent);
    }

    /** Corrige a resposta da questão de fixação, registra os pontos e marca o conteúdo como concluído. */
    @Transactional
    public AnswerResultDTO answerQuestion(UUID assignmentStudentId, UUID contentId, AnswerRequestDTO dto,
                                          String username) {
        AssignmentStudent assignmentStudent = assignmentService.findOwnedStudentAssignment(assignmentStudentId, username);
        Contents content = findContentOfAssignment(assignmentStudent, contentId);
        Question question = content.getQuestion();
        if (question == null) {
            throw new BadRequestException("Este conteúdo não possui questão de fixação.");
        }

        boolean correct = answersMatch(dto.answer(), question.getCorrectAnswer());
        int points = correct && question.getPoints() != null ? question.getPoints() : 0;

        StudentProgress progress = findOrCreateProgress(assignmentStudent, content);
        progress.setAnswer(dto.answer().trim());
        progress.setCorrect(correct);
        progress.setPointsEarned(points);
        progress.setCompleted(true);
        progress.setCompletedAt(LocalDateTime.now(clock));
        progressRepository.save(progress);
        recalculate(assignmentStudent);

        return new AnswerResultDTO(correct, question.getCorrectAnswer(), question.getExplanation(), points,
                toProgressDTO(assignmentStudent));
    }

    /** Professor acompanha o progresso de todos os alunos de uma atribuição sua. */
    @Transactional(readOnly = true)
    public List<StudentAssignmentProgressDTO> getAssignmentProgressForTeacher(UUID assignmentId, String username) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException("Atribuição não encontrada."));
        if (!assignment.getTeacher().getUser().getUsername().equals(username)) {
            throw new ForbiddenException("Esta atribuição pertence a outro professor.");
        }
        return assignment.getStudents().stream()
                .sorted(Comparator.comparing(as -> as.getStudent().getFirstName(), String.CASE_INSENSITIVE_ORDER))
                .map(as -> new StudentAssignmentProgressDTO(
                        as.getId(),
                        as.getStudent().getId(),
                        as.getStudent().getUser().getUsername(),
                        as.getStudent().getFirstName(),
                        as.getStudent().getLastName(),
                        as.getPercentage(),
                        Boolean.TRUE.equals(as.getCompleted()),
                        as.getCompletedAt(),
                        as.getGrade()))
                .toList();
    }

    AssignmentProgressDTO toProgressDTO(AssignmentStudent assignmentStudent) {
        List<Contents> contents = allContents(assignmentStudent);
        Map<UUID, StudentProgress> byContent = progressByContent(assignmentStudent);
        List<ContentProgressDTO> items = contents.stream()
                .map(content -> {
                    StudentProgress p = byContent.get(content.getId());
                    return p == null
                            ? new ContentProgressDTO(content.getId(), false, null, null, null, 0)
                            : new ContentProgressDTO(content.getId(), Boolean.TRUE.equals(p.getCompleted()),
                            p.getCompletedAt(), p.getAnswer(), p.getCorrect(), p.getPointsEarned());
                })
                .toList();
        int completedCount = (int) items.stream().filter(ContentProgressDTO::completed).count();
        int points = items.stream().mapToInt(i -> i.pointsEarned() == null ? 0 : i.pointsEarned()).sum();
        return new AssignmentProgressDTO(
                assignmentStudent.getId(),
                assignmentStudent.getPercentage() == null ? 0 : assignmentStudent.getPercentage(),
                Boolean.TRUE.equals(assignmentStudent.getCompleted()),
                assignmentStudent.getCompletedAt(),
                contents.size(),
                completedCount,
                points,
                items);
    }

    private void recalculate(AssignmentStudent assignmentStudent) {
        List<Contents> contents = allContents(assignmentStudent);
        Map<UUID, StudentProgress> byContent = progressByContent(assignmentStudent);
        long done = contents.stream()
                .map(c -> byContent.get(c.getId()))
                .filter(p -> p != null && Boolean.TRUE.equals(p.getCompleted()))
                .count();
        int points = byContent.values().stream()
                .mapToInt(p -> p.getPointsEarned() == null ? 0 : p.getPointsEarned())
                .sum();

        double percentage = calculatePercentage(done, contents.size());
        boolean finished = !contents.isEmpty() && done == contents.size();
        assignmentStudent.setPercentage(percentage);
        assignmentStudent.setGrade((double) points);
        if (finished && !Boolean.TRUE.equals(assignmentStudent.getCompleted())) {
            assignmentStudent.setCompletedAt(LocalDateTime.now(clock));
        } else if (!finished) {
            assignmentStudent.setCompletedAt(null);
        }
        assignmentStudent.setCompleted(finished);
        assignmentStudentRepository.save(assignmentStudent);
    }

    static double calculatePercentage(long completed, int total) {
        if (total == 0) {
            return 0;
        }
        return Math.round(completed * 1000.0 / total) / 10.0;
    }

    /** Compara ignorando maiúsculas, acentos, espaços extras e pontuação final. */
    static boolean answersMatch(String given, String expected) {
        if (given == null || expected == null) {
            return false;
        }
        return normalize(given).equals(normalize(expected));
    }

    private static String normalize(String value) {
        String noAccents = Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return noAccents.toLowerCase(Locale.ROOT)
                .trim()
                .replaceAll("[.!?;,]+$", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private List<Contents> allContents(AssignmentStudent assignmentStudent) {
        return assignmentStudent.getAssignment().getStudyPlan().getDays().stream()
                .flatMap(day -> day.getContents().stream())
                .toList();
    }

    private Map<UUID, StudentProgress> progressByContent(AssignmentStudent assignmentStudent) {
        return progressRepository.findByStudentIdAndAssignmentId(
                        assignmentStudent.getStudent().getId(), assignmentStudent.getAssignment().getId())
                .stream()
                .collect(Collectors.toMap(p -> p.getContent().getId(), Function.identity(), (a, b) -> a));
    }

    private Contents findContentOfAssignment(AssignmentStudent assignmentStudent, UUID contentId) {
        Contents content = contentRepository.findById(contentId)
                .orElseThrow(() -> new NotFoundException("Conteúdo não encontrado."));
        UUID planId = assignmentStudent.getAssignment().getStudyPlan().getId();
        if (!content.getDay().getStudyPlan().getId().equals(planId)) {
            throw new BadRequestException("Este conteúdo não faz parte desta atribuição.");
        }
        return content;
    }

    private StudentProgress findOrCreateProgress(AssignmentStudent assignmentStudent, Contents content) {
        return progressRepository.findByStudentIdAndAssignmentIdAndContentId(
                        assignmentStudent.getStudent().getId(), assignmentStudent.getAssignment().getId(), content.getId())
                .orElseGet(() -> {
                    StudentProgress progress = new StudentProgress();
                    progress.setStudent(assignmentStudent.getStudent());
                    progress.setAssignment(assignmentStudent.getAssignment());
                    progress.setContent(content);
                    progress.setCompleted(false);
                    return progress;
                });
    }
}
