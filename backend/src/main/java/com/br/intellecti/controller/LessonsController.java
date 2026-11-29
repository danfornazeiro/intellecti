package com.br.intellecti.controller;

import com.br.intellecti.config.springSecurity.JWTUserData;
import com.br.intellecti.dto.files.AttachmentDTO;
import com.br.intellecti.dto.lessons.request.ContentRequestDTO;
import com.br.intellecti.dto.lessons.request.DayRequestDTO;
import com.br.intellecti.dto.lessons.request.QuestionRequestDTO;
import com.br.intellecti.dto.lessons.response.QuestionResponseDTO;
import com.br.intellecti.dto.lessons.request.StudyPlanRequestDTO;
import com.br.intellecti.dto.lessons.response.StudyPlanResponseDTO;
import com.br.intellecti.service.LessonsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/lessons")
@Tag(name = "Planos de estudo (professor)")
public class LessonsController {

    private final LessonsService lessonsService;

    public LessonsController(LessonsService lessonsService) {
        this.lessonsService = lessonsService;
    }

    @PostMapping("/createStudyPlan")
    @Operation(summary = "Cria um plano de estudo (rascunho ou publicado)")
    public ResponseEntity<UUID> createStudyPlan(@Valid @RequestBody StudyPlanRequestDTO dto,
                                                @AuthenticationPrincipal JWTUserData user) {
        return ResponseEntity.ok(lessonsService.createStudyPlan(dto, user.username()));
    }

    @PostMapping("/study-plan/{studyPlanId}/add-day")
    @Operation(summary = "Adiciona um dia ao plano")
    public ResponseEntity<UUID> addDay(@PathVariable UUID studyPlanId, @Valid @RequestBody DayRequestDTO dto,
                                       @AuthenticationPrincipal JWTUserData user) {
        return ResponseEntity.ok(lessonsService.addDay(studyPlanId, dto, user.username()));
    }

    @PostMapping("/study-plan/{dayId}/add-content")
    @Operation(summary = "Adiciona um conteúdo ao dia")
    public ResponseEntity<UUID> addContent(@PathVariable UUID dayId, @Valid @RequestBody ContentRequestDTO dto,
                                           @AuthenticationPrincipal JWTUserData user) {
        return ResponseEntity.ok(lessonsService.addContent(dayId, dto, user.username()));
    }

    @PatchMapping("/study-plan/{studyPlanId}/publish")
    @Operation(summary = "Publica um plano em rascunho")
    public ResponseEntity<UUID> publishStudyPlan(@PathVariable UUID studyPlanId,
                                                 @AuthenticationPrincipal JWTUserData user) {
        return ResponseEntity.ok(lessonsService.publishStudyPlan(studyPlanId, user.username()));
    }

    @GetMapping("/get-all-study-plans")
    @Operation(summary = "Lista os planos do professor logado (mantido por compatibilidade com o front)")
    public List<StudyPlanResponseDTO> getAllStudyPlans(@AuthenticationPrincipal JWTUserData user) {
        return lessonsService.getAllMyStudyPlans(user.username());
    }

    @GetMapping("/get-study-plans-by-id/{studyPlanId}")
    @Operation(summary = "Consulta um plano completo (dias e conteúdos)")
    public StudyPlanResponseDTO getStudyPlansById(@PathVariable UUID studyPlanId,
                                                  @AuthenticationPrincipal JWTUserData user) {
        return lessonsService.getStudyPlanById(studyPlanId, user.username());
    }

    @GetMapping("/count-my-lessons")
    @Operation(summary = "Quantidade de planos criados pelo professor logado")
    public long countStudyPlans(@AuthenticationPrincipal JWTUserData user) {
        return lessonsService.countStudyPlans(user.username());
    }

    @GetMapping("/get-my-lessons")
    @Operation(summary = "Lista os planos do professor logado")
    public List<StudyPlanResponseDTO> getAllMyStudyPlans(@AuthenticationPrincipal JWTUserData user) {
        return lessonsService.getAllMyStudyPlans(user.username());
    }

    @DeleteMapping("/delete/{studyPlanId}")
    @Operation(summary = "Exclui o plano e tudo que depende dele (inclusive atribuições)")
    public ResponseEntity<Void> deleteStudyPlan(@PathVariable UUID studyPlanId,
                                                @AuthenticationPrincipal JWTUserData user) {
        lessonsService.deleteStudyPlan(studyPlanId, user.username());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/study-plan/{studyPlanId}")
    @Operation(summary = "Edita título, descrição e status do plano")
    public StudyPlanResponseDTO updateStudyPlan(@PathVariable UUID studyPlanId,
                                                @Valid @RequestBody StudyPlanRequestDTO dto,
                                                @AuthenticationPrincipal JWTUserData user) {
        return lessonsService.updateStudyPlan(studyPlanId, dto, user.username());
    }

    @PutMapping("/day/{dayId}")
    @Operation(summary = "Edita um dia do plano")
    public ResponseEntity<Void> updateDay(@PathVariable UUID dayId, @Valid @RequestBody DayRequestDTO dto,
                                          @AuthenticationPrincipal JWTUserData user) {
        lessonsService.updateDay(dayId, dto, user.username());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/day/{dayId}")
    @Operation(summary = "Remove um dia e seus conteúdos")
    public ResponseEntity<Void> deleteDay(@PathVariable UUID dayId, @AuthenticationPrincipal JWTUserData user) {
        lessonsService.deleteDay(dayId, user.username());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/content/{contentId}")
    @Operation(summary = "Edita um conteúdo")
    public ResponseEntity<Void> updateContent(@PathVariable UUID contentId, @Valid @RequestBody ContentRequestDTO dto,
                                              @AuthenticationPrincipal JWTUserData user) {
        lessonsService.updateContent(contentId, dto, user.username());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/content/{contentId}")
    @Operation(summary = "Remove um conteúdo")
    public ResponseEntity<Void> deleteContent(@PathVariable UUID contentId,
                                              @AuthenticationPrincipal JWTUserData user) {
        lessonsService.deleteContent(contentId, user.username());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/content/{contentId}/question")
    @Operation(summary = "Cria ou substitui a questão de fixação do conteúdo")
    public QuestionResponseDTO saveQuestion(@PathVariable UUID contentId, @Valid @RequestBody QuestionRequestDTO dto,
                                            @AuthenticationPrincipal JWTUserData user) {
        return lessonsService.saveQuestion(contentId, dto, user.username());
    }

    @DeleteMapping("/content/{contentId}/question")
    @Operation(summary = "Remove a questão de fixação do conteúdo")
    public ResponseEntity<Void> deleteQuestion(@PathVariable UUID contentId,
                                               @AuthenticationPrincipal JWTUserData user) {
        lessonsService.deleteQuestion(contentId, user.username());
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/content/{contentId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Anexa um arquivo ao conteúdo (PDF, imagem, áudio, vídeo, Office...)")
    public AttachmentDTO uploadContentFile(@PathVariable UUID contentId, @RequestParam("file") MultipartFile file,
                                           @AuthenticationPrincipal JWTUserData user) {
        return lessonsService.attachFile(contentId, file, user.username());
    }

    @GetMapping("/content/{contentId}/files")
    @Operation(summary = "Lista os anexos do conteúdo")
    public List<AttachmentDTO> listContentFiles(@PathVariable UUID contentId,
                                                @AuthenticationPrincipal JWTUserData user) {
        return lessonsService.listFiles(contentId, user.username());
    }
}
