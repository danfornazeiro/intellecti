package com.br.intellecti.dto.lessons.request;

public record DayRequestDTO(
        Integer number,
        String title,
        String description,
        Boolean isCompleted
        //set study plan
) {
}
