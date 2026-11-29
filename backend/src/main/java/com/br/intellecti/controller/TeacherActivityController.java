package com.br.intellecti.controller;

import com.br.intellecti.config.springSecurity.JWTUserData;
import com.br.intellecti.dto.activities.ActivityDTO;
import com.br.intellecti.dto.activities.ActivityQuestionDTO;
import com.br.intellecti.dto.activities.ActivityRequestDTO;
import com.br.intellecti.dto.activities.GradeRequestDTO;
import com.br.intellecti.dto.activities.PointsDTO;
import com.br.intellecti.dto.activities.TeacherWeeklyActivityDTO;
import com.br.intellecti.dto.activities.QuestionRequestDTO;
import com.br.intellecti.dto.activities.SubmissionDTO;
import com.br.intellecti.dto.activities.TopicDTO;
import com.br.intellecti.dto.activities.TopicRequestDTO;
import com.br.intellecti.dto.files.AttachmentDTO;
import com.br.intellecti.models.enums.ActivityCategory;
import com.br.intellecti.service.activities.ActivityLibraryService;
import com.br.intellecti.service.activities.ActivityQuestionService;
import com.br.intellecti.service.activities.ExampleContentService;
import com.br.intellecti.service.activities.PointsService;
import com.br.intellecti.service.activities.SubmissionService;
import com.br.intellecti.service.activities.WeeklyReviewService;
import org.springframework.format.annotation.DateTimeFormat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/teacher/activities")
@Tag(name = "Atividades (professor)", description = "Abas, pastas de tema e atividades")
public class TeacherActivityController {

    private final ActivityLibraryService service;
    private final ActivityQuestionService questionService;
    private final SubmissionService submissionService;
    private final WeeklyReviewService weeklyReviewService;
    private final PointsService pointsService;
    private final ExampleContentService exampleContentService;

    public TeacherActivityController(ActivityLibraryService service, ActivityQuestionService questionService,
                                     SubmissionService submissionService, WeeklyReviewService weeklyReviewService,
                                     PointsService pointsService, ExampleContentService exampleContentService) {
        this.service = service;
        this.questionService = questionService;
        this.submissionService = submissionService;
        this.weeklyReviewService = weeklyReviewService;
        this.pointsService = pointsService;
        this.exampleContentService = exampleContentService;
    }

    @PostMapping("/examples")
    @Operation(summary = "Cria pastas de exemplo (Present Perfect e Wild Animals) para o professor logado")
    public List<TopicDTO> createExamples(@AuthenticationPrincipal JWTUserData user) {
        return exampleContentService.createExamples(user.username());
    }

    @GetMapping("/weekly")
    @Operation(summary = "Atividades de revisão semanal do professor na semana da data, com nº de entregas")
    public List<TeacherWeeklyActivityDTO> weekly(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal JWTUserData user) {
        return weeklyReviewService.forTeacher(user.username(), date);
    }

    @GetMapping("/ranking")
    @Operation(summary = "Ranking completo de pontos dos alunos")
    public List<PointsDTO> ranking() {
        return pointsService.ranking();
    }

    @GetMapping("/topics")
    @Operation(summary = "Lista as pastas do professor (opcionalmente por aba: GRAMMAR, VOCABULARY, SKILLS)")
    public List<TopicDTO> listTopics(@RequestParam(required = false) ActivityCategory category,
                                     @AuthenticationPrincipal JWTUserData user) {
        return service.listTopics(user.username(), category);
    }

    @PostMapping("/topics")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria uma pasta de tema")
    public TopicDTO createTopic(@Valid @RequestBody TopicRequestDTO dto, @AuthenticationPrincipal JWTUserData user) {
        return service.createTopic(dto, user.username());
    }

    @GetMapping("/topics/{topicId}")
    @Operation(summary = "Detalhe da pasta com todas as atividades")
    public TopicDTO getTopic(@PathVariable UUID topicId, @AuthenticationPrincipal JWTUserData user) {
        return service.getTopic(topicId, user.username());
    }

    @PutMapping("/topics/{topicId}")
    @Operation(summary = "Edita a pasta")
    public TopicDTO updateTopic(@PathVariable UUID topicId, @Valid @RequestBody TopicRequestDTO dto,
                                @AuthenticationPrincipal JWTUserData user) {
        return service.updateTopic(topicId, dto, user.username());
    }

    @DeleteMapping("/topics/{topicId}")
    @Operation(summary = "Exclui a pasta e todas as suas atividades")
    public ResponseEntity<Void> deleteTopic(@PathVariable UUID topicId, @AuthenticationPrincipal JWTUserData user) {
        service.deleteTopic(topicId, user.username());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/topics/{topicId}/activities")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria uma atividade na pasta")
    public ActivityDTO createActivity(@PathVariable UUID topicId, @Valid @RequestBody ActivityRequestDTO dto,
                                      @AuthenticationPrincipal JWTUserData user) {
        return service.createActivity(topicId, dto, user.username());
    }

    @GetMapping("/{activityId}")
    @Operation(summary = "Detalhe da atividade")
    public ActivityDTO getActivity(@PathVariable UUID activityId, @AuthenticationPrincipal JWTUserData user) {
        return service.getActivity(activityId, user.username());
    }

    @PutMapping("/{activityId}")
    @Operation(summary = "Edita a atividade (inclui publicar/despublicar)")
    public ActivityDTO updateActivity(@PathVariable UUID activityId, @Valid @RequestBody ActivityRequestDTO dto,
                                      @AuthenticationPrincipal JWTUserData user) {
        return service.updateActivity(activityId, dto, user.username());
    }

    @DeleteMapping("/{activityId}")
    @Operation(summary = "Exclui a atividade")
    public ResponseEntity<Void> deleteActivity(@PathVariable UUID activityId, @AuthenticationPrincipal JWTUserData user) {
        service.deleteActivity(activityId, user.username());
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{activityId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Anexa um arquivo à atividade")
    public AttachmentDTO uploadFile(@PathVariable UUID activityId, @RequestParam("file") MultipartFile file,
                                    @AuthenticationPrincipal JWTUserData user) {
        return service.attachFile(activityId, file, user.username());
    }

    @PostMapping("/{activityId}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Adiciona uma questão ao quiz/teste (múltipla escolha, verdadeiro/falso ou resposta curta)")
    public ActivityQuestionDTO addQuestion(@PathVariable UUID activityId, @Valid @RequestBody QuestionRequestDTO dto,
                                           @AuthenticationPrincipal JWTUserData user) {
        return questionService.addQuestion(activityId, dto, user.username());
    }

    @PutMapping("/questions/{questionId}")
    @Operation(summary = "Edita uma questão")
    public ActivityQuestionDTO updateQuestion(@PathVariable UUID questionId, @Valid @RequestBody QuestionRequestDTO dto,
                                              @AuthenticationPrincipal JWTUserData user) {
        return questionService.updateQuestion(questionId, dto, user.username());
    }

    @DeleteMapping("/questions/{questionId}")
    @Operation(summary = "Remove uma questão")
    public ResponseEntity<Void> deleteQuestion(@PathVariable UUID questionId, @AuthenticationPrincipal JWTUserData user) {
        questionService.deleteQuestion(questionId, user.username());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{activityId}/submissions")
    @Operation(summary = "Entregas dos alunos para a atividade")
    public List<SubmissionDTO> submissions(@PathVariable UUID activityId, @AuthenticationPrincipal JWTUserData user) {
        return submissionService.listForTeacher(activityId, user.username());
    }

    @PutMapping("/submissions/{submissionId}/grade")
    @Operation(summary = "Corrige a entrega (nota de 0 até a pontuação da atividade) com comentário")
    public SubmissionDTO grade(@PathVariable UUID submissionId, @Valid @RequestBody GradeRequestDTO dto,
                               @AuthenticationPrincipal JWTUserData user) {
        return submissionService.grade(submissionId, dto, user.username());
    }
}
