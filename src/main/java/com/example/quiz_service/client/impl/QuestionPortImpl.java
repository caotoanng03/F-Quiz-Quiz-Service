package com.example.quiz_service.client.impl;

import com.example.quiz_service.domain.*;
import com.example.quiz_service.util.enums.*;
import com.example.quiz_service.port.QuestionPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class QuestionPortImpl implements QuestionPort {

    private final WebClient webClient;

    @Override
    public List<Question> findByQuizUuid(UUID quizUuid) {
        log.debug("Calling adaptor: findQuestionsByQuizUuid={}", quizUuid);

        return webClient.get()
                .uri("/api/data/questions/quiz/{quizUuid}", quizUuid)
                .retrieve()
                .bodyToFlux(Question.class)
                .collectList()
                .block();
    }

    @Override
    public List<Question> findByQuizUuidAndStatus(UUID quizUuid, QuestionStatus status) {
        log.debug("Calling adaptor: findQuestionsByQuizUuid={}, status={}", quizUuid, status);

        return webClient.get()
                .uri("/api/data/questions/quiz/{quizUuid}/status/{status}", quizUuid, status)
                .retrieve()
                .bodyToFlux(Question.class)
                .collectList()
                .block();
    }

    @Override
    public Optional<Question> findByUuid(UUID uuid) {
        log.debug("Calling adaptor: findQuestionByUuid={}", uuid);

        try {
            Question question = webClient.get()
                    .uri("/api/data/questions/{uuid}", uuid)
                    .retrieve()
                    .bodyToMono(Question.class)
                    .block();

            return Optional.ofNullable(question);
        } catch (Exception e) {
            log.error("Error finding question by UUID: {}", uuid, e);
            return Optional.empty();
        }
    }

    @Override
    public Question save(Question question) {
        log.debug("Calling adaptor: save question");

        return webClient.post()
                .uri("/api/data/questions")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .bodyValue(question)
                .retrieve()
                .bodyToMono(Question.class)
                .block();
    }

    @Override
    public void deleteByUuid(UUID uuid, UUID deletedBy) {
        log.debug("Calling adaptor: deleteQuestion, uuid={}", uuid);

        webClient.delete()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/data/questions/{uuid}")
                        .queryParam("deletedBy", deletedBy)
                        .build(uuid))
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    @Override
    public long countByQuizUuid(UUID quizUuid) {
        log.debug("Calling adaptor: countQuestionsByQuizUuid={}", quizUuid);

        Long count = webClient.get()
                .uri("/api/data/questions/quiz/{quizUuid}/count", quizUuid)
                .retrieve()
                .bodyToMono(Long.class)
                .block();

        return count != null ? count : 0L;
    }

    @Override
    public Integer findMaxOrderByQuizId(Long quizId) {
        log.debug("Calling adaptor: findMaxOrderByQuizId={}", quizId);

        return webClient.get()
                .uri("/api/data/questions/quiz-id/{quizId}/max-order", quizId)
                .retrieve()
                .bodyToMono(Integer.class)
                .block();
    }
}
