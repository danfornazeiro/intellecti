package com.br.intellecti.repository;

import com.br.intellecti.models.lessons.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AssignmentRepository extends JpaRepository<Assignment, UUID> {
    List<Assignment> findByTeacherUserUsernameOrderByDueDateAsc(String username);

    List<Assignment> findByStudyPlanId(UUID studyPlanId);

    List<Assignment> findByDueDateBefore(LocalDate date);
}
