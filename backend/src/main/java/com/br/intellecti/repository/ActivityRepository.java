package com.br.intellecti.repository;

import com.br.intellecti.models.activities.Activity;
import com.br.intellecti.models.enums.ActivityStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ActivityRepository extends JpaRepository<Activity, UUID> {

    /** Atividades de revisão semanal cujo período [início, prazo] cruza a semana informada. */
    @Query("""
            select a from Activity a
            where a.weeklyReview = true and a.status = :status
              and a.availableAt <= :weekEnd and a.dueDate >= :weekStart
            order by a.dueDate, a.title
            """)
    List<Activity> findWeeklyReviews(@Param("weekStart") LocalDate weekStart, @Param("weekEnd") LocalDate weekEnd,
                                     @Param("status") ActivityStatus status);

    @Query("""
            select a from Activity a
            where a.weeklyReview = true and a.topic.teacher.user.username = :username
              and a.availableAt <= :weekEnd and a.dueDate >= :weekStart
            order by a.dueDate, a.title
            """)
    List<Activity> findTeacherWeeklyReviews(@Param("username") String username,
                                            @Param("weekStart") LocalDate weekStart,
                                            @Param("weekEnd") LocalDate weekEnd);
}
