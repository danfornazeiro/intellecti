package com.br.intellecti.dto.activities;

import com.br.intellecti.models.enums.ActivityAudience;
import com.br.intellecti.models.enums.ActivityCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TopicRequestDTO(
        @NotNull(message = "Escolha a aba: Gramática, Vocabulário ou Skills.")
        ActivityCategory category,
        @NotBlank(message = "Informe o nome do tema.")
        @Size(max = 255, message = "Nome muito longo.")
        String title,
        String description,
        ActivityAudience audience
) {
}
