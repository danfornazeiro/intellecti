package com.br.intellecti.repository;

import com.br.intellecti.models.activities.ActivityQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ActivityQuestionRepository extends JpaRepository<ActivityQuestion, UUID> {
}
