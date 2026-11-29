package com.br.intellecti.dto.register.student;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentRequestDTO(
        @NotBlank(message = "Informe o nome.")
        @Size(max = 255, message = "Nome muito longo.")
        String firstName,
        @NotBlank(message = "Informe o sobrenome.")
        @Size(max = 255, message = "Sobrenome muito longo.")
        String lastName,
        @NotBlank(message = "Informe o e-mail.")
        @Email(message = "E-mail inválido.")
        String email,
        @NotBlank(message = "Informe a senha.")
        String password,
        @NotBlank(message = "Informe o nome de usuário.")
        @Size(min = 3, max = 50, message = "O nome de usuário deve ter entre 3 e 50 caracteres.")
        String username
) {
}
