package com.br.intellecti.controller;

import com.br.intellecti.config.springSecurity.JWTUserData;
import com.br.intellecti.dto.assignment.withoutStudents.response.AssignmentStudentResponseDTO;
import com.br.intellecti.dto.progress.AnswerRequestDTO;
import com.br.intellecti.dto.progress.AnswerResultDTO;
import com.br.intellecti.dto.progress.AssignmentProgressDTO;
import com.br.intellecti.service.AssignmentService;
import com.br.intellecti.service.StudentProgressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/student-assignment")
@Tag(name = "Atribuições (aluno)")
public class StudentAssignmentController {

    private final AssignmentService assignmentService;
    private final StudentProgressService progressService;

    public StudentAssignmentController(AssignmentService assignmentService, StudentProgressService progressService) {
        this.assignmentService = assignmentService;
        this.progressService = progressService;
    }

    @GetMapping("/get-my-assignment")
    @Operation(summary = "Atribuições do aluno logado, com prazos e percentual de progresso")
    public List<AssignmentStudentResponseDTO> studentAssignment(@AuthenticationPrincipal JWTUserData user) {
        return assignmentService.studentAssignment(user.username());
    }

    @GetMapping("/{assignmentStudentId}/progress")
    @Operation(summary = "Progresso do aluno logado na atribuição (por conteúdo)")
    public AssignmentProgressDTO progress(@PathVariable UUID assignmentStudentId,
                                          @AuthenticationPrincipal JWTUserData user) {
        return progressService.getProgress(assignmentStudentId, user.username());
    }

    @PostMapping("/{assignmentStudentId}/contents/{contentId}/complete")
    @Operation(summary = "Marca um conteúdo como concluído e recalcula o percentual")
    public AssignmentProgressDTO complete(@PathVariable UUID assignmentStudentId, @PathVariable UUID contentId,
                                          @AuthenticationPrincipal JWTUserData user) {
        return progressService.setContentCompleted(assignmentStudentId, contentId, true, user.username());
    }

    @DeleteMapping("/{assignmentStudentId}/contents/{contentId}/complete")
    @Operation(summary = "Desmarca a conclusão de um conteúdo")
    public AssignmentProgressDTO uncomplete(@PathVariable UUID assignmentStudentId, @PathVariable UUID contentId,
                                            @AuthenticationPrincipal JWTUserData user) {
        return progressService.setContentCompleted(assignmentStudentId, contentId, false, user.username());
    }

    @PostMapping("/{assignmentStudentId}/contents/{contentId}/answer")
    @Operation(summary = "Responde a questão de fixação do conteúdo; devolve acerto, gabarito, explicação e pontos")
    public AnswerResultDTO answer(@PathVariable UUID assignmentStudentId, @PathVariable UUID contentId,
                                  @Valid @RequestBody AnswerRequestDTO dto,
                                  @AuthenticationPrincipal JWTUserData user) {
        return progressService.answerQuestion(assignmentStudentId, contentId, dto, user.username());
    }
}
