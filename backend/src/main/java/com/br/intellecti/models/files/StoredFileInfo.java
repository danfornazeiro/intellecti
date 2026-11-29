package com.br.intellecti.models.files;

import java.time.LocalDateTime;
import java.util.UUID;

/** Projeção sem os bytes do arquivo, usada em listagens e checagens de acesso. */
public interface StoredFileInfo {
    UUID getId();

    String getOriginalName();

    String getContentType();

    Long getSizeBytes();

    UUID getUploadedBy();

    LocalDateTime getCreatedAt();

    UUID getContentId();

    UUID getActivityId();

    UUID getSubmissionId();
}
