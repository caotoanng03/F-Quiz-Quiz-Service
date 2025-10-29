package com.example.quiz_service.client.impl;

import com.example.quiz_service.domain.QuizResponse;
import com.example.quiz_service.port.QuizResponsePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class QuizResponsePortImpl implements QuizResponsePort {

    private final WebClient webClient;

    @Override
    public List<QuizResponse> findByAttemptId(Long attemptId) {
        log.debug("Calling adaptor: findResponsesByAttemptId={}", attemptId);

        return webClient.get()
                .uri("/api/data/responses/attempt/{attemptId}", attemptId)
                .retrieve()
                .bodyToFlux(QuizResponse.class)
                .collectList()
                .block();
    }

    @Override
    public Optional<QuizResponse> findByAttemptIdAndQuestionId(Long attemptId, Long questionId) {
        log.debug("Calling adaptor: findResponseByAttemptIdAndQuestionId");

        try {
            QuizResponse response = webClient.get()
                    .uri("/api/data/responses/attempt/{attemptId}/question/{questionId}", attemptId, questionId)
                    .retrieve()
                    .bodyToMono(QuizResponse.class)
                    .block();

            return Optional.ofNullable(response);
        } catch (Exception e) {
            log.error("Error finding response", e);
            return Optional.empty();
        }
    }

    @Override
    public QuizResponse save(QuizResponse response) {
        log.debug("Calling adaptor: save response");

        return webClient.post()
                .uri("/api/data/responses")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .bodyValue(response)
                .retrieve()
                .bodyToMono(QuizResponse.class)
                .block();
    }

    @Override
    public List<QuizResponse> saveAll(List<QuizResponse> responses) {
        log.debug("Calling adaptor: save multiple responses");

        return webClient.post()
                .uri("/api/data/responses/batch")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .bodyValue(responses)
                .retrieve()
                .bodyToFlux(QuizResponse.class)
                .collectList()
                .block();
    }

    @Override
    public long countCorrectByAttemptId(Long attemptId) {
        log.debug("Calling adaptor: countCorrectByAttemptId={}", attemptId);

        Long count = webClient.get()
                .uri("/api/data/responses/attempt/{attemptId}/count-correct", attemptId)
                .retrieve()
                .bodyToMono(Long.class)
                .block();

        return count != null ? count : 0L;
    }

    @Override
    public Double sumPointsByAttemptId(Long attemptId) {
        log.debug("Calling adaptor: sumPointsByAttemptId={}", attemptId);

        return webClient.get()
                .uri("/api/data/responses/attempt/{attemptId}/sum-points", attemptId)
                .retrieve()
                .bodyToMono(Double.class)
                .block();
    }

    @Override
    public long countByAttemptId(Long attemptId) {
        log.debug("Calling adaptor: countResponsesByAttemptId={}", attemptId);

        Long count = webClient.get()
                .uri("/api/data/responses/attempt/{attemptId}/count", attemptId)
                .retrieve()
                .bodyToMono(Long.class)
                .block();

        return count != null ? count : 0L;
    }
}
