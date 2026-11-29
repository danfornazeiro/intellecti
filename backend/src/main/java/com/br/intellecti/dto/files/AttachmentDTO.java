package com.br.intellecti.dto.files;

import com.br.intellecti.models.files.StoredFileInfo;

import java.time.LocalDateTime;
import java.util.UUID;

public record AttachmentDTO(
        UUID id,
        String name,
        String contentType,
        long size,
        LocalDateTime uploadedAt,
        String downloadUrl
) {
    public static AttachmentDTO from(StoredFileInfo info) {
        return new AttachmentDTO(info.getId(), info.getOriginalName(), info.getContentType(),
                info.getSizeBytes(), info.getCreatedAt(), "/api/files/" + info.getId());
    }
}
