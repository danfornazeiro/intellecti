package com.br.intellecti.dto.lessons.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DayRequestDTO(
        @NotNull(message = "Informe o número do dia.")
        @Min(value = 1, message = "O número do dia deve ser maior que zero.")
        Integer number,
        @NotBlank(message = "Informe o título do dia.")
        @Size(max = 255, message = "Título muito longo.")
        String title,
        @NotNull(message = "Informe a descrição do dia.")
        String description
) {
}
