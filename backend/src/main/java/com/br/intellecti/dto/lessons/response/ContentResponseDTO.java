package com.br.intellecti.dto.lessons.response;

import com.br.intellecti.dto.files.AttachmentDTO;

import java.util.List;
import java.util.UUID;

public record ContentResponseDTO(
        UUID id,
        String title,
        String content,
        Integer orderIndex,
        QuestionResponseDTO question,
        List<AttachmentDTO> attachments) {
}
