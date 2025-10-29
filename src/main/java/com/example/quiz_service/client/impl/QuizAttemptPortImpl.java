package com.example.quiz_service.client.impl;


import com.example.quiz_service.client.PageResponse;
import com.example.quiz_service.util.enums.AttemptStatus;
import com.example.quiz_service.domain.QuizAttempt;
import com.example.quiz_service.port.QuizAttemptPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class QuizAttemptPortImpl implements QuizAttemptPort {

    private final WebClient webClient;

    @Override
    public Optional<QuizAttempt> findByUuid(UUID uuid) {
        log.debug("Calling adaptor: findAttemptByUuid={}", uuid);

        try {
            QuizAttempt attempt = webClient.get()
                    .uri("/api/data/attempts/{uuid}", uuid)
                    .retrieve()
                    .bodyToMono(QuizAttempt.class)
                    .block();

            return Optional.ofNullable(attempt);
        } catch (Exception e) {
            log.error("Error finding attempt by UUID: {}", uuid, e);
            return Optional.empty();
        }
    }

    @Override
    public Page<QuizAttempt> findByQuizUuid(UUID quizUuid, Pageable pageable) {
        log.debug("Calling adaptor: findAttemptsByQuizUuid={}", quizUuid);

        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/data/attempts/quiz/{quizUuid}")
                        .queryParam("page", pageable.getPageNumber())
                        .queryParam("size", pageable.getPageSize())
                        .build(quizUuid))
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageResponse<QuizAttempt>>() {})
                .map(response -> new PageImpl<>(response.getContent(), pageable, response.getTotalElements()))
                .block();
    }

    @Override
    public List<QuizAttempt> findByNickname(String nickname) {
        log.debug("Calling adaptor: findAttemptsByNickname={}", nickname);

        return webClient.get()
                .uri("/api/data/attempts/nickname/{nickname}", nickname)
                .retrieve()
                .bodyToFlux(QuizAttempt.class)
                .collectList()
                .block();
    }

    @Override
    public List<QuizAttempt> findByQuizUuidAndStatus(UUID quizUuid, AttemptStatus status) {
        log.debug("Calling adaptor: findAttemptsByQuizUuid={}, status={}", quizUuid, status);

        return webClient.get()
                .uri("/api/data/attempts/quiz/{quizUuid}/status/{status}", quizUuid, status)
                .retrieve()
                .bodyToFlux(QuizAttempt.class)
                .collectList()
                .block();
    }

    @Override
    public QuizAttempt save(QuizAttempt attempt) {
        log.debug("Calling adaptor: save attempt");

        return webClient.post()
                .uri("/api/data/attempts")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .bodyValue(attempt)
                .retrieve()
                .bodyToMono(QuizAttempt.class)
                .block();
    }

    @Override
    public long countByQuizUuid(UUID quizUuid) {
        log.debug("Calling adaptor: countAttemptsByQuizUuid={}", quizUuid);

        Long count = webClient.get()
                .uri("/api/data/attempts/quiz/{quizUuid}/count", quizUuid)
                .retrieve()
                .bodyToMono(Long.class)
                .block();

        return count != null ? count : 0L;
    }

    @Override
    public long countCompletedByQuizUuid(UUID quizUuid) {
        log.debug("Calling adaptor: countCompletedAttemptsByQuizUuid={}", quizUuid);

        Long count = webClient.get()
                .uri("/api/data/attempts/quiz/{quizUuid}/count-completed", quizUuid)
                .retrieve()
                .bodyToMono(Long.class)
                .block();

        return count != null ? count : 0L;
    }

    @Override
    public Double calculateAverageScore(UUID quizUuid) {
        log.debug("Calling adaptor: calculateAverageScore, quizUuid={}", quizUuid);

        return webClient.get()
                .uri("/api/data/attempts/quiz/{quizUuid}/average-score", quizUuid)
                .retrieve()
                .bodyToMono(Double.class)
                .block();
    }

    @Override
    public Double calculateAverageTime(UUID quizUuid) {
        log.debug("Calling adaptor: calculateAverageTime, quizUuid={}", quizUuid);

        return webClient.get()
                .uri("/api/data/attempts/quiz/{quizUuid}/average-time", quizUuid)
                .retrieve()
                .bodyToMono(Double.class)
                .block();
    }
}

