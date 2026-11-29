package com.br.intellecti.dto.lessons.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ContentRequestDTO(
        @NotBlank(message = "Informe o título do conteúdo.")
        @Size(max = 255, message = "Título muito longo.")
        String title,
        @NotBlank(message = "Informe o texto do conteúdo.")
        String content,
        @NotNull(message = "Informe a ordem do conteúdo.")
        @Min(value = 0, message = "A ordem não pode ser negativa.")
        Integer orderIndex
) {
}
