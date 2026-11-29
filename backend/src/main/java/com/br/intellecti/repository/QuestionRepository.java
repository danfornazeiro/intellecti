package com.br.intellecti.repository;

import com.br.intellecti.models.lessons.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface QuestionRepository extends JpaRepository<Question, UUID> {
}
