package com.br.intellecti.repository;

import com.br.intellecti.models.activities.ActivitySubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ActivitySubmissionRepository extends JpaRepository<ActivitySubmission, UUID> {

    Optional<ActivitySubmission> findByActivityIdAndStudentUserUsername(UUID activityId, String username);

    List<ActivitySubmission> findByActivityIdOrderBySubmittedAtAsc(UUID activityId);

    List<ActivitySubmission> findByStudentUserUsernameAndActivityIdIn(String username, Collection<UUID> activityIds);

    long countByActivityId(UUID activityId);

    List<ActivitySubmission> findByStudentUserUsernameOrderBySubmittedAtDesc(String username);

    List<ActivitySubmission> findByActivityTopicTeacherUserUsernameOrderBySubmittedAtDesc(String username);

    /** [studentId, soma dos pontos, soma dos pontos de revisão semanal, atividades corrigidas] */
    @Query("""
            select s.student.id,
                   coalesce(sum(s.score), 0),
                   coalesce(sum(case when s.activity.weeklyReview = true then s.score else 0 end), 0),
                   count(s)
            from ActivitySubmission s
            where s.status = com.br.intellecti.models.enums.SubmissionStatus.GRADED
            group by s.student.id
            """)
    List<Object[]> sumPointsByStudent();
}
