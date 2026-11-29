package com.br.intellecti.dto.activities;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record GradeRequestDTO(
        @NotNull(message = "Informe a nota.")
        @Min(value = 0, message = "A nota não pode ser negativa.")
        Integer score,
        String feedback
) {
}
