package com.example.quiz_service.port;


import com.example.quiz_service.domain.Question;
import com.example.quiz_service.util.enums.QuestionStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QuestionPort {

    List<Question> findByQuizUuid(UUID quizUuid);

    List<Question> findByQuizUuidAndStatus(UUID quizUuid, QuestionStatus status);

    Optional<Question> findByUuid(UUID uuid);

    Question save(Question question);

    void deleteByUuid(UUID uuid, UUID deletedBy);

    long countByQuizUuid(UUID quizUuid);

    Integer findMaxOrderByQuizId(Long quizId);
}
