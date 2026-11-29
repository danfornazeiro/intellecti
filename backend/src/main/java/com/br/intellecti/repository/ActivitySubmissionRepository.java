package com.br.intellecti.repository;

import com.br.intellecti.models.activities.ActivitySubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ActivitySubmissionRepository extends JpaRepository<ActivitySubmission, UUID> {

    Optional<ActivitySubmission> findByActivityIdAndStudentUserUsername(UUID activityId, String username);

    List<ActivitySubmission> findByActivityIdOrderBySubmittedAtAsc(UUID activityId);

    List<ActivitySubmission> findByStudentUserUsernameAndActivityIdIn(String username, Collection<UUID> activityIds);
}
