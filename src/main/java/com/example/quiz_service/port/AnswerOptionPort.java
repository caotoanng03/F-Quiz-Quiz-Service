package com.example.quiz_service.port;


import com.example.quiz_service.domain.AnswerOption;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnswerOptionPort {

    List<AnswerOption> findByQuestionUuid(UUID questionUuid);

    List<AnswerOption> findCorrectAnswersByQuestionId(Long questionId);

    Optional<AnswerOption> findByUuid(UUID uuid);

    AnswerOption save(AnswerOption answerOption);

    List<AnswerOption> saveAll(List<AnswerOption> answerOptions);

    void deleteByUuid(UUID uuid, UUID deletedBy);

    long countByQuestionUuid(UUID questionUuid);
}
