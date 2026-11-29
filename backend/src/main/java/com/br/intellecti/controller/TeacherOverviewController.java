package com.br.intellecti.controller;

import com.br.intellecti.config.springSecurity.JWTUserData;
import com.br.intellecti.dto.teacher.StudentDetailDTO;
import com.br.intellecti.dto.teacher.TeacherOverviewDTO;
import com.br.intellecti.service.TeacherOverviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teacher/overview")
@Tag(name = "Painel do professor")
public class TeacherOverviewController {

    private final TeacherOverviewService service;

    public TeacherOverviewController(TeacherOverviewService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Indicadores reais para o Dashboard e o Analytics do professor")
    public TeacherOverviewDTO overview(@AuthenticationPrincipal JWTUserData user) {
        return service.overview(user.username());
    }

    @GetMapping("/students/{studentId}")
    @Operation(summary = "Detalhe do aluno: pontos, atribuições e entregas nas atividades do professor")
    public StudentDetailDTO student(@PathVariable java.util.UUID studentId, @AuthenticationPrincipal JWTUserData user) {
        return service.studentDetail(studentId, user.username());
    }
}
