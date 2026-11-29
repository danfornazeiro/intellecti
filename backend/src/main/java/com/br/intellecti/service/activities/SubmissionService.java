package com.br.intellecti.service.activities;

import com.br.intellecti.dto.activities.ActivityMapper;
import com.br.intellecti.dto.activities.GradeRequestDTO;
import com.br.intellecti.dto.activities.QuizSubmissionDTO;
import com.br.intellecti.dto.activities.SubmissionDTO;
import com.br.intellecti.dto.files.AttachmentDTO;
import com.br.intellecti.exception.BadRequestException;
import com.br.intellecti.exception.ForbiddenException;
import com.br.intellecti.exception.NotFoundException;
import com.br.intellecti.models.activities.Activity;
import com.br.intellecti.models.activities.ActivityQuestion;
import com.br.intellecti.models.activities.ActivitySubmission;
import com.br.intellecti.models.activities.SubmissionAnswer;
import com.br.intellecti.models.enums.ActivityType;
import com.br.intellecti.models.enums.SubmissionStatus;
import com.br.intellecti.models.users.Student;
import com.br.intellecti.repository.ActivitySubmissionRepository;
import com.br.intellecti.repository.StudentRepository;
import com.br.intellecti.service.files.FileStorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Entregas dos alunos.
 * <ul>
 *   <li>Explicação, vídeo e Wordwall: o aluno conclui e ganha os pontos da atividade.</li>
 *   <li>Exercício de escrita (texto) e de caderno (foto/arquivo): ficam aguardando a correção do professor.</li>
 *   <li>Quiz e teste: corrigidos automaticamente. O quiz pode ser refeito; o teste tem uma tentativa.</li>
 * </ul>
 * Entregas só são aceitas entre a data de início e o prazo final da atividade.
 */
@Service
public class SubmissionService {

    private final StudentActivityService studentActivityService;
    private final ActivityLibraryService libraryService;
    private final ActivitySubmissionRepository submissionRepository;
    private final StudentRepository studentRepository;
    private final FileStorageService fileStorageService;
    private final ActivityMapper mapper;
    private final Clock clock;

    public SubmissionService(StudentActivityService studentActivityService, ActivityLibraryService libraryService,
                             ActivitySubmissionRepository submissionRepository, StudentRepository studentRepository,
                             FileStorageService fileStorageService, ActivityMapper mapper, Clock clock) {
        this.studentActivityService = studentActivityService;
        this.libraryService = libraryService;
        this.submissionRepository = submissionRepository;
        this.studentRepository = studentRepository;
        this.fileStorageService = fileStorageService;
        this.mapper = mapper;
        this.clock = clock;
    }

    // ---------- Aluno ----------

    @Transactional(readOnly = true)
    public Optional<SubmissionDTO> mySubmission(UUID activityId, String username) {
        studentActivityService.findPublished(activityId);
        return submissionRepository.findByActivityIdAndStudentUserUsername(activityId, username)
                .map(s -> toDTO(s, s.getStatus() == SubmissionStatus.GRADED));
    }

    /** Entrega de exercícios (texto e/ou arquivos) e conclusão de explicação, vídeo e Wordwall. */
    @Transactional
    public SubmissionDTO submit(UUID activityId, String answerText, List<MultipartFile> files, String username) {
        Activity activity = studentActivityService.findPublished(activityId);
        if (activity.getType().hasQuestions()) {
            throw new BadRequestException("Para quiz e teste, envie as respostas das questões.");
        }
        checkWindow(activity);
        Student student = currentStudent(username);
        ActivitySubmission submission = submissionRepository
                .findByActivityIdAndStudentUserUsername(activityId, username)
                .orElseGet(() -> newSubmission(activity, student));

        if (activity.getType().isManualGrading() && submission.getStatus() == SubmissionStatus.GRADED) {
            throw new BadRequestException("Esta entrega já foi corrigida pelo professor.");
        }

        List<MultipartFile> uploads = files == null ? List.of() : files.stream().filter(f -> !f.isEmpty()).toList();
        String text = answerText == null || answerText.isBlank() ? null : answerText.trim();
        LocalDateTime now = LocalDateTime.now(clock);
        submission.setSubmittedAt(now);
        submission.setMaxScore(activity.maxScore());

        switch (activity.getType()) {
            case WRITING_EXERCISE -> {
                if (text == null) {
                    throw new BadRequestException("Escreva a sua resposta antes de enviar.");
                }
                submission.setAnswerText(text);
                submission.setStatus(SubmissionStatus.SUBMITTED);
            }
            case NOTEBOOK_EXERCISE -> {
                boolean hasFiles = !uploads.isEmpty() || (submission.getId() != null
                        && !fileStorageService.groupBySubmission(List.of(submission.getId())).isEmpty());
                if (!hasFiles) {
                    throw new BadRequestException("Envie a foto ou o arquivo do exercício feito no caderno.");
                }
                submission.setAnswerText(text);
                submission.setStatus(SubmissionStatus.SUBMITTED);
            }
            default -> {
                // Explicação, vídeo e Wordwall: conclusão vale a pontuação integral.
                submission.setAnswerText(text);
                submission.setStatus(SubmissionStatus.GRADED);
                submission.setScore(activity.maxScore());
                submission.setGradedAt(now);
            }
        }

        ActivitySubmission saved = submissionRepository.save(submission);
        UUID uploader = student.getUser().getId();
        uploads.forEach(file -> fileStorageService.store(file, uploader, stored -> stored.setSubmissionId(saved.getId())));
        return toDTO(saved, saved.getStatus() == SubmissionStatus.GRADED);
    }

    /** Quiz e teste de conhecimento: correção automática e pontuação imediata. */
    @Transactional
    public SubmissionDTO submitQuiz(UUID activityId, QuizSubmissionDTO dto, String username) {
        Activity activity = studentActivityService.findPublished(activityId);
        if (!activity.getType().hasQuestions()) {
            throw new BadRequestException("Esta atividade não é um quiz nem um teste.");
        }
        if (activity.getQuestions().isEmpty()) {
            throw new BadRequestException("Esta atividade ainda não possui questões.");
        }
        checkWindow(activity);
        Student student = currentStudent(username);
        ActivitySubmission submission = submissionRepository
                .findByActivityIdAndStudentUserUsername(activityId, username)
                .orElseGet(() -> newSubmission(activity, student));
        if (activity.getType() == ActivityType.KNOWLEDGE_TEST && submission.getId() != null) {
            throw new BadRequestException("O teste de conhecimento permite apenas uma tentativa.");
        }

        Map<UUID, String> answers = dto.answers().stream()
                .collect(Collectors.toMap(QuizSubmissionDTO.Answer::questionId,
                        a -> a.answer() == null ? "" : a.answer(), (a, b) -> b));
        submission.getAnswers().clear();
        int score = 0;
        for (ActivityQuestion question : activity.getQuestions()) {
            String given = answers.get(question.getId());
            boolean correct = ActivityQuestionService.isCorrect(question, given);
            int earned = correct ? question.getPoints() : 0;
            score += earned;

            SubmissionAnswer answer = new SubmissionAnswer();
            answer.setSubmission(submission);
            answer.setQuestion(question);
            answer.setAnswer(given == null ? null : given.trim());
            answer.setCorrect(correct);
            answer.setPointsEarned(earned);
            submission.getAnswers().add(answer);
        }

        LocalDateTime now = LocalDateTime.now(clock);
        submission.setStatus(SubmissionStatus.GRADED);
        submission.setScore(score);
        submission.setMaxScore(activity.maxScore());
        submission.setSubmittedAt(now);
        submission.setGradedAt(now);
        return toDTO(submissionRepository.save(submission), true);
    }

    /** Histórico de entregas do aluno (mais recentes primeiro). */
    @Transactional(readOnly = true)
    public List<SubmissionDTO> myHistory(String username) {
        return submissionRepository.findByStudentUserUsernameOrderBySubmittedAtDesc(username).stream()
                .map(s -> mapper.toSubmissionDTO(s, List.of(), s.getStatus() == SubmissionStatus.GRADED))
                .toList();
    }

    // ---------- Professor ----------

    @Transactional(readOnly = true)
    public List<SubmissionDTO> listForTeacher(UUID activityId, String username) {
        libraryService.findOwnedActivity(activityId, username);
        List<ActivitySubmission> submissions = submissionRepository.findByActivityIdOrderBySubmittedAtAsc(activityId);
        Map<UUID, List<AttachmentDTO>> files = fileStorageService.groupBySubmission(
                submissions.stream().map(ActivitySubmission::getId).toList());
        return submissions.stream()
                .map(s -> mapper.toSubmissionDTO(s, files.getOrDefault(s.getId(), List.of()), true))
                .toList();
    }

    @Transactional
    public SubmissionDTO grade(UUID submissionId, GradeRequestDTO dto, String username) {
        ActivitySubmission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new NotFoundException("Entrega não encontrada."));
        Activity activity = submission.getActivity();
        if (!activity.getTopic().getTeacher().getUser().getUsername().equals(username)) {
            throw new ForbiddenException("Esta entrega pertence a uma atividade de outro professor.");
        }
        if (dto.score() > submission.getMaxScore()) {
            throw new BadRequestException("A nota máxima desta atividade é " + submission.getMaxScore() + ".");
        }
        submission.setScore(dto.score());
        submission.setFeedback(dto.feedback() == null || dto.feedback().isBlank() ? null : dto.feedback().trim());
        submission.setStatus(SubmissionStatus.GRADED);
        submission.setGradedAt(LocalDateTime.now(clock));
        return toDTO(submissionRepository.save(submission), true);
    }

    // ---------- Apoio ----------

    /** Entregas do aluno nas atividades informadas, por atividade. */
    @Transactional(readOnly = true)
    public Map<UUID, ActivitySubmission> submissionsByActivity(String username, List<UUID> activityIds) {
        if (activityIds.isEmpty()) {
            return Map.of();
        }
        return submissionRepository.findByStudentUserUsernameAndActivityIdIn(username, activityIds).stream()
                .collect(Collectors.toMap(s -> s.getActivity().getId(), Function.identity()));
    }

    private void checkWindow(Activity activity) {
        LocalDate today = LocalDate.now(clock);
        if (activity.getAvailableAt() != null && today.isBefore(activity.getAvailableAt())) {
            throw new BadRequestException("Esta atividade ainda não está disponível.");
        }
        if (activity.getDueDate() != null && today.isAfter(activity.getDueDate())) {
            throw new BadRequestException("O prazo desta atividade já encerrou.");
        }
    }

    private Student currentStudent(String username) {
        return studentRepository.findByUserUsername(username)
                .orElseThrow(() -> new NotFoundException("Aluno não encontrado."));
    }

    private static ActivitySubmission newSubmission(Activity activity, Student student) {
        ActivitySubmission submission = new ActivitySubmission();
        submission.setActivity(activity);
        submission.setStudent(student);
        return submission;
    }

    private SubmissionDTO toDTO(ActivitySubmission submission, boolean revealAnswers) {
        List<AttachmentDTO> files = fileStorageService.groupBySubmission(List.of(submission.getId()))
                .getOrDefault(submission.getId(), List.of());
        return mapper.toSubmissionDTO(submission, files, revealAnswers);
    }
}
