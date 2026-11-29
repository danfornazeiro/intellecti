package com.br.intellecti.controller;

import com.br.intellecti.config.springSecurity.JWTUserData;
import com.br.intellecti.dto.activities.ActivityDTO;
import com.br.intellecti.dto.activities.PointsDTO;
import com.br.intellecti.dto.activities.WeeklyReviewDTO;
import com.br.intellecti.dto.activities.QuizSubmissionDTO;
import com.br.intellecti.dto.activities.SubmissionDTO;
import com.br.intellecti.dto.activities.TopicDTO;
import com.br.intellecti.models.enums.ActivityCategory;
import com.br.intellecti.service.activities.PointsService;
import com.br.intellecti.service.activities.StudentActivityService;
import com.br.intellecti.service.activities.SubmissionService;
import com.br.intellecti.service.activities.WeeklyReviewService;
import org.springframework.format.annotation.DateTimeFormat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/student/activities")
@Tag(name = "Atividades (aluno)")
public class StudentActivityController {

    private final StudentActivityService service;
    private final SubmissionService submissionService;
    private final WeeklyReviewService weeklyReviewService;
    private final PointsService pointsService;

    public StudentActivityController(StudentActivityService service, SubmissionService submissionService,
                                     WeeklyReviewService weeklyReviewService, PointsService pointsService) {
        this.service = service;
        this.submissionService = submissionService;
        this.weeklyReviewService = weeklyReviewService;
        this.pointsService = pointsService;
    }

    @GetMapping("/weekly")
    @Operation(summary = "Revisão semanal: atividades valendo pontos na semana (segunda a domingo) da data")
    public WeeklyReviewDTO weekly(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                  @AuthenticationPrincipal JWTUserData user) {
        return weeklyReviewService.forStudent(user.username(), date);
    }

    @GetMapping("/submissions")
    @Operation(summary = "Histórico de entregas e notas do aluno logado")
    public List<SubmissionDTO> history(@AuthenticationPrincipal JWTUserData user) {
        return submissionService.myHistory(user.username());
    }

    @GetMapping("/points")
    @Operation(summary = "Pontuação e posição do aluno logado no ranking")
    public PointsDTO myPoints(@AuthenticationPrincipal JWTUserData user) {
        return pointsService.myPoints(user.username());
    }

    @GetMapping("/ranking")
    @Operation(summary = "Ranking dos 10 alunos com mais pontos")
    public List<PointsDTO> ranking() {
        return pointsService.ranking().stream().limit(10)
                .map(p -> new PointsDTO(p.studentId(), p.username(), p.firstName(), null, p.totalPoints(),
                        p.activityPoints(), p.weeklyReviewPoints(), p.assignmentPoints(), p.gradedActivities(),
                        p.streak(), p.rank()))
                .toList();
    }

    @GetMapping("/topics")
    @Operation(summary = "Pastas com atividades publicadas (opcionalmente por aba)")
    public List<TopicDTO> listTopics(@RequestParam(required = false) ActivityCategory category) {
        return service.listTopics(category);
    }

    @GetMapping("/topics/{topicId}")
    @Operation(summary = "Pasta com as atividades publicadas e o status das entregas do aluno")
    public TopicDTO getTopic(@PathVariable UUID topicId, @AuthenticationPrincipal JWTUserData user) {
        return service.getTopic(topicId, user.username());
    }

    @GetMapping("/{activityId}")
    @Operation(summary = "Detalhe de uma atividade publicada (questões sem gabarito)")
    public ActivityDTO getActivity(@PathVariable UUID activityId, @AuthenticationPrincipal JWTUserData user) {
        return service.getActivity(activityId, user.username());
    }

    @GetMapping("/{activityId}/submission")
    @Operation(summary = "Entrega do aluno logado (204 se ainda não entregou)")
    public ResponseEntity<SubmissionDTO> mySubmission(@PathVariable UUID activityId,
                                                      @AuthenticationPrincipal JWTUserData user) {
        return submissionService.mySubmission(activityId, user.username())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping(value = "/{activityId}/submission", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Envia exercício (texto e/ou fotos/arquivos) ou conclui explicação, vídeo e Wordwall")
    public SubmissionDTO submit(@PathVariable UUID activityId,
                                @RequestParam(value = "answerText", required = false) String answerText,
                                @RequestParam(value = "files", required = false) List<MultipartFile> files,
                                @AuthenticationPrincipal JWTUserData user) {
        return submissionService.submit(activityId, answerText, files, user.username());
    }

    @PostMapping("/{activityId}/quiz")
    @Operation(summary = "Envia as respostas do quiz/teste e recebe a correção automática")
    public SubmissionDTO submitQuiz(@PathVariable UUID activityId, @Valid @RequestBody QuizSubmissionDTO dto,
                                    @AuthenticationPrincipal JWTUserData user) {
        return submissionService.submitQuiz(activityId, dto, user.username());
    }
}
