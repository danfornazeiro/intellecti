package com.br.intellecti.controller;

import com.br.intellecti.config.springSecurity.JWTUserData;
import com.br.intellecti.dto.student.StudentResponseGetAllDTO;
import com.br.intellecti.dto.teacher.TeacherResponseGetMeDTO;
import com.br.intellecti.service.MeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
@Tag(name = "Perfil")
public class MeController {

    private final MeService meService;

    public MeController(MeService meService) {
        this.meService = meService;
    }

    @GetMapping("/teacher")
    @Operation(summary = "Dados do professor logado")
    public TeacherResponseGetMeDTO getTeacher(@AuthenticationPrincipal JWTUserData user) {
        return meService.getTeacher(user.username());
    }

    @GetMapping("/student")
    @Operation(summary = "Dados do aluno logado, com streak e dias acessados")
    public StudentResponseGetAllDTO getMeStudent(@AuthenticationPrincipal JWTUserData user) {
        return meService.getMeStudent(user.username());
    }
}
