package com.br.intellecti.repository;

import com.br.intellecti.models.lessons.AssignmentStudent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AssignmentStudentRepository extends JpaRepository<AssignmentStudent, UUID> {
    List<AssignmentStudent> findByStudentUserUsernameOrderByAssignmentDueDateAsc(String username);

    boolean existsByStudentUserUsernameAndAssignmentStudyPlanId(String username, UUID studyPlanId);

    /** [studentId, soma das notas das atribuições] */
    @org.springframework.data.jpa.repository.Query("""
            select a.student.id, coalesce(sum(a.grade), 0) from AssignmentStudent a group by a.student.id
            """)
    List<Object[]> sumGradesByStudent();
}
