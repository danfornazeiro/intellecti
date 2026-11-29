package com.br.intellecti.controller;

import com.br.intellecti.config.springSecurity.JWTUserData;
import com.br.intellecti.dto.assignment.OpenedStudyPlanResponseDTO;
import com.br.intellecti.dto.assignment.withStudents.request.AssignmentRequestDTO;
import com.br.intellecti.dto.assignment.withStudents.response.AssignmentResponseDTO;
import com.br.intellecti.dto.progress.StudentAssignmentProgressDTO;
import com.br.intellecti.service.AssignmentService;
import com.br.intellecti.service.StudentProgressService;
import com.br.intellecti.service.OpenAssignmentAndStudyPlan;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/assignment")
@Tag(name = "Atribuições")
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final OpenAssignmentAndStudyPlan openAssignmentAndStudyPlan;
    private final StudentProgressService progressService;

    public AssignmentController(AssignmentService assignmentService,
                                OpenAssignmentAndStudyPlan openAssignmentAndStudyPlan,
                                StudentProgressService progressService) {
        this.assignmentService = assignmentService;
        this.openAssignmentAndStudyPlan = openAssignmentAndStudyPlan;
        this.progressService = progressService;
    }

    @GetMapping("/{assignmentId}/progress")
    @Operation(summary = "Professor acompanha o progresso e a nota de cada aluno na atribuição")
    public List<StudentAssignmentProgressDTO> assignmentProgress(@PathVariable UUID assignmentId,
                                                                 @AuthenticationPrincipal JWTUserData user) {
        return progressService.getAssignmentProgressForTeacher(assignmentId, user.username());
    }

    @PostMapping("/create")
    @Operation(summary = "Professor atribui um plano publicado a um ou vários alunos (datas em dd/MM/yyyy)")
    public ResponseEntity<UUID> createAssignment(@AuthenticationPrincipal JWTUserData user,
                                                 @Valid @RequestBody AssignmentRequestDTO dto) {
        return ResponseEntity.ok(assignmentService.createAssignment(user.username(), dto));
    }

    @GetMapping("/get-all")
    @Operation(summary = "Atribuições criadas pelo professor logado")
    public List<AssignmentResponseDTO> getAllAssignments(@AuthenticationPrincipal JWTUserData user) {
        return assignmentService.getAllAssignments(user.username());
    }

    @GetMapping("/open/{studyAssignmentId}")
    @Operation(summary = "Aluno abre a própria atribuição e recebe o plano completo")
    public OpenedStudyPlanResponseDTO loadStudyPlan(@PathVariable UUID studyAssignmentId,
                                                    @AuthenticationPrincipal JWTUserData user) {
        return openAssignmentAndStudyPlan.loadStudyPlan(studyAssignmentId, user.username());
    }
}
