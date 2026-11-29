package com.br.intellecti.repository;

import com.br.intellecti.models.lessons.StudentProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentProgressRepository extends JpaRepository<StudentProgress, UUID> {

    List<StudentProgress> findByStudentIdAndAssignmentId(UUID studentId, UUID assignmentId);

    Optional<StudentProgress> findByStudentIdAndAssignmentIdAndContentId(UUID studentId, UUID assignmentId, UUID contentId);
}
