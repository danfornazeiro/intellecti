package com.br.intellecti.controller;

import com.br.intellecti.config.springSecurity.JWTUserData;
import com.br.intellecti.dto.lessons.request.ContentRequestDTO;
import com.br.intellecti.dto.lessons.request.DayRequestDTO;
import com.br.intellecti.dto.lessons.request.StudyPlanRequestDTO;
import com.br.intellecti.dto.lessons.response.StudyPlanResponseDTO;
import com.br.intellecti.service.LessonsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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
}
