package com.example.quiz_service.client.impl;

import com.example.quiz_service.client.PageResponse;
import com.example.quiz_service.domain.*;
import com.example.quiz_service.util.enums.*;
import com.example.quiz_service.port.QuizPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class QuizPortImpl implements QuizPort {

    private final WebClient webClient;

    @Override
    public Page<Quiz> findAll(Pageable pageable) {
        log.debug("Calling adaptor: findAll quizzes, page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());

        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/data/quizzes")
                        .queryParam("page", pageable.getPageNumber())
                        .queryParam("size", pageable.getPageSize())
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageResponse<Quiz>>() {})
                .map(response -> new PageImpl<>(response.getContent(), pageable, response.getTotalElements()))
                .block();
    }

    @Override
    public Page<Quiz> findByStatus(QuizStatus status, Pageable pageable) {
        log.debug("Calling adaptor: findByStatus={}", status);

        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/data/quizzes/status/{status}")
                        .queryParam("page", pageable.getPageNumber())
                        .queryParam("size", pageable.getPageSize())
                        .build(status))
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageResponse<Quiz>>() {})
                .map(response -> new PageImpl<>(response.getContent(), pageable, response.getTotalElements()))
                .block();
    }

    @Override
    public Page<Quiz> findByType(QuizType type, Pageable pageable) {
        log.debug("Calling adaptor: findByType={}", type);

        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/data/quizzes/type/{type}")
                        .queryParam("page", pageable.getPageNumber())
                        .queryParam("size", pageable.getPageSize())
                        .build(type))
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageResponse<Quiz>>() {})
                .map(response -> new PageImpl<>(response.getContent(), pageable, response.getTotalElements()))
                .block();
    }

    @Override
    public Page<Quiz> findByCreator(UUID creatorId, Pageable pageable) {
        log.debug("Calling adaptor: findByCreator={}", creatorId);

        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/data/quizzes/creator/{creatorId}")
                        .queryParam("page", pageable.getPageNumber())
                        .queryParam("size", pageable.getPageSize())
                        .build(creatorId))
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageResponse<Quiz>>() {})
                .map(response -> new PageImpl<>(response.getContent(), pageable, response.getTotalElements()))
                .block();
    }

    @Override
    public Page<Quiz> search(String title, QuizType type, QuizStatus status, Pageable pageable) {
        log.debug("Calling adaptor: search quizzes");

        return webClient.get()
                .uri(uriBuilder -> {
                    var builder = uriBuilder
                            .path("/api/data/quizzes/search")
                            .queryParam("page", pageable.getPageNumber())
                            .queryParam("size", pageable.getPageSize());

                    if (title != null) builder.queryParam("title", title);
                    if (type != null) builder.queryParam("type", type);
                    if (status != null) builder.queryParam("status", status);

                    return builder.build();
                })
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageResponse<Quiz>>() {})
                .map(response -> new PageImpl<>(response.getContent(), pageable, response.getTotalElements()))
                .block();
    }

    @Override
    public Optional<Quiz> findByUuid(UUID uuid) {
        log.debug("Calling adaptor: findByUuid={}", uuid);

        try {
            Quiz quiz = webClient.get()
                    .uri("/api/data/quizzes/{uuid}", uuid)
                    .retrieve()
                    .bodyToMono(Quiz.class)
                    .block();

            return Optional.ofNullable(quiz);
        } catch (Exception e) {
            log.error("Error finding quiz by UUID: {}", uuid, e);
            return Optional.empty();
        }
    }

    @Override
    public Quiz save(Quiz quiz) {
        log.debug("Calling adaptor: save quiz, uuid={}", quiz.getUuid());

        return webClient.post()
                .uri("/api/data/quizzes")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .bodyValue(quiz)
                .retrieve()
                .bodyToMono(Quiz.class)
                .block();
    }

    @Override
    public void deleteByUuid(UUID uuid, UUID deletedBy) {
        log.debug("Calling adaptor: deleteByUuid={}", uuid);

        webClient.delete()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/data/quizzes/{uuid}")
                        .queryParam("deletedBy", deletedBy)
                        .build(uuid))
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    @Override
    public long countByCreator(UUID creatorId) {
        log.debug("Calling adaptor: countByCreator={}", creatorId);

        Long count = webClient.get()
                .uri("/api/data/quizzes/creator/{creatorId}/count", creatorId)
                .retrieve()
                .bodyToMono(Long.class)
                .block();

        return count != null ? count : 0L;
    }
}

