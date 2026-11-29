package com.br.intellecti.repository;

import com.br.intellecti.models.files.StoredFile;
import com.br.intellecti.models.files.StoredFileInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StoredFileRepository extends JpaRepository<StoredFile, UUID> {

    Optional<StoredFileInfo> findInfoById(UUID id);

    List<StoredFileInfo> findByContentIdInOrderByCreatedAtAsc(Collection<UUID> contentIds);

    List<StoredFileInfo> findByActivityIdInOrderByCreatedAtAsc(Collection<UUID> activityIds);

    List<StoredFileInfo> findBySubmissionIdInOrderByCreatedAtAsc(Collection<UUID> submissionIds);
}
