package com.example.quiz_service.port;

import com.example.quiz_service.domain.QuizResponse;

import java.util.List;
import java.util.Optional;

public interface QuizResponsePort {

    List<QuizResponse> findByAttemptId(Long attemptId);

    Optional<QuizResponse> findByAttemptIdAndQuestionId(Long attemptId, Long questionId);

    QuizResponse save(QuizResponse response);

    List<QuizResponse> saveAll(List<QuizResponse> responses);

    long countCorrectByAttemptId(Long attemptId);

    Double sumPointsByAttemptId(Long attemptId);

    long countByAttemptId(Long attemptId);
}
