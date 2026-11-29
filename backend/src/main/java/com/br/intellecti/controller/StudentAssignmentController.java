package com.br.intellecti.controller;

import com.br.intellecti.config.springSecurity.JWTUserData;
import com.br.intellecti.dto.assignment.withoutStudents.response.AssignmentStudentResponseDTO;
import com.br.intellecti.service.AssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student-assignment")
@Tag(name = "Atribuições (aluno)")
public class StudentAssignmentController {

    private final AssignmentService assignmentService;

    public StudentAssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping("/get-my-assignment")
    @Operation(summary = "Atribuições do aluno logado, com prazos e percentual de progresso")
    public List<AssignmentStudentResponseDTO> studentAssignment(@AuthenticationPrincipal JWTUserData user) {
        return assignmentService.studentAssignment(user.username());
    }
}
