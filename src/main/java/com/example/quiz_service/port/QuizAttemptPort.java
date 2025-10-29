package com.example.quiz_service.port;


import com.example.quiz_service.domain.QuizAttempt;
import com.example.quiz_service.util.enums.AttemptStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QuizAttemptPort {

    Optional<QuizAttempt> findByUuid(UUID uuid);

    Page<QuizAttempt> findByQuizUuid(UUID quizUuid, Pageable pageable);

    List<QuizAttempt> findByNickname(String nickname);

    List<QuizAttempt> findByQuizUuidAndStatus(UUID quizUuid, AttemptStatus status);

    QuizAttempt save(QuizAttempt attempt);

    long countByQuizUuid(UUID quizUuid);

    long countCompletedByQuizUuid(UUID quizUuid);

    Double calculateAverageScore(UUID quizUuid);

    Double calculateAverageTime(UUID quizUuid);
}
