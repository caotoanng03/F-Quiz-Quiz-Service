package com.example.quiz_service.port;

import com.example.quiz_service.domain.Quiz;
import com.example.quiz_service.util.enums.QuizStatus;
import com.example.quiz_service.util.enums.QuizType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

/**
 * Port interface for Quiz data operations.
 * Implementation will be in Quiz Adaptor service.
 */
public interface QuizPort {

    Page<Quiz> findAll(Pageable pageable);

    Page<Quiz> findByStatus(QuizStatus status, Pageable pageable);

    Page<Quiz> findByType(QuizType type, Pageable pageable);

    Page<Quiz> findByCreator(UUID creatorId, Pageable pageable);

    Page<Quiz> search(String title, QuizType type, QuizStatus status, Pageable pageable);

    Optional<Quiz> findByUuid(UUID uuid);

    Quiz save(Quiz quiz);

    void deleteByUuid(UUID uuid, UUID deletedBy);

    long countByCreator(UUID creatorId);
}

