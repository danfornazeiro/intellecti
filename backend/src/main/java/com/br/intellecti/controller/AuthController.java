package com.br.intellecti.controller;

import com.br.intellecti.dto.login.LoginRequest;
import com.br.intellecti.dto.login.LoginResponse;
import com.br.intellecti.dto.register.student.StudentRequestDTO;
import com.br.intellecti.dto.register.student.StudentResponseDTO;
import com.br.intellecti.dto.register.teacher.TeacherRequestDTO;
import com.br.intellecti.dto.register.teacher.TeacherResponseDTO;
import com.br.intellecti.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Cadastro e login")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Login com usuário e senha; retorna o token JWT e atualiza o streak do aluno")
    public LoginResponse login(@Valid @RequestBody LoginRequest loginRequest) {
        return authService.login(loginRequest);
    }

    @PostMapping("/register/student")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastro de aluno")
    public StudentResponseDTO registerStudent(@Valid @RequestBody StudentRequestDTO studentRequestDTO) {
        return authService.registerStudent(studentRequestDTO);
    }

    @PostMapping("/register/teacher")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastro de professor")
    public TeacherResponseDTO registerTeacher(@Valid @RequestBody TeacherRequestDTO teacherRequestDTO) {
        return authService.registerTeacher(teacherRequestDTO);
    }
}
