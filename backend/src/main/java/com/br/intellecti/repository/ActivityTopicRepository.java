package com.br.intellecti.repository;

import com.br.intellecti.models.activities.ActivityTopic;
import com.br.intellecti.models.enums.ActivityCategory;
import com.br.intellecti.models.enums.ActivityStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ActivityTopicRepository extends JpaRepository<ActivityTopic, UUID> {

    List<ActivityTopic> findByTeacherUserUsernameOrderByTitleAsc(String username);

    List<ActivityTopic> findByTeacherUserUsernameAndCategoryOrderByTitleAsc(String username, ActivityCategory category);

    /** Pastas visíveis para os alunos: possuem ao menos uma atividade publicada. */
    @Query("""
            select distinct t from ActivityTopic t join t.activities a
            where a.status = :status and (:category is null or t.category = :category)
            order by t.title
            """)
    List<ActivityTopic> findVisibleTopics(@Param("category") ActivityCategory category,
                                          @Param("status") ActivityStatus status);
}
