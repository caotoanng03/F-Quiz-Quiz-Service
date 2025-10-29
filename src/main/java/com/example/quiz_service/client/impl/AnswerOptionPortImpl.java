package com.example.quiz_service.client.impl;

import com.example.quiz_service.domain.AnswerOption;
import com.example.quiz_service.port.AnswerOptionPort;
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
public class AnswerOptionPortImpl implements AnswerOptionPort {

    private final WebClient webClient;

    @Override
    public List<AnswerOption> findByQuestionUuid(UUID questionUuid) {
        log.debug("Calling adaptor: findAnswerOptionsByQuestionUuid={}", questionUuid);

        return webClient.get()
                .uri("/api/data/answer-options/question/{questionUuid}", questionUuid)
                .retrieve()
                .bodyToFlux(AnswerOption.class)
                .collectList()
                .block();
    }

    @Override
    public List<AnswerOption> findCorrectAnswersByQuestionId(Long questionId) {
        log.debug("Calling adaptor: findCorrectAnswersByQuestionId={}", questionId);

        return webClient.get()
                .uri("/api/data/answer-options/question-id/{questionId}/correct", questionId)
                .retrieve()
                .bodyToFlux(AnswerOption.class)
                .collectList()
                .block();
    }

    @Override
    public Optional<AnswerOption> findByUuid(UUID uuid) {
        log.debug("Calling adaptor: findAnswerOptionByUuid={}", uuid);

        try {
            AnswerOption option = webClient.get()
                    .uri("/api/data/answer-options/{uuid}", uuid)
                    .retrieve()
                    .bodyToMono(AnswerOption.class)
                    .block();

            return Optional.ofNullable(option);
        } catch (Exception e) {
            log.error("Error finding answer option by UUID: {}", uuid, e);
            return Optional.empty();
        }
    }

    @Override
    public AnswerOption save(AnswerOption answerOption) {
        log.debug("Calling adaptor: save answer option");

        return webClient.post()
                .uri("/api/data/answer-options")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .bodyValue(answerOption)
                .retrieve()
                .bodyToMono(AnswerOption.class)
                .block();
    }

    @Override
    public List<AnswerOption> saveAll(List<AnswerOption> answerOptions) {
        log.debug("Calling adaptor: save multiple answer options");

        return webClient.post()
                .uri("/api/data/answer-options/batch")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .bodyValue(answerOptions)
                .retrieve()
                .bodyToFlux(AnswerOption.class)
                .collectList()
                .block();
    }

    @Override
    public void deleteByUuid(UUID uuid, UUID deletedBy) {
        log.debug("Calling adaptor: deleteQuestion, uuid={}", uuid);

        webClient.delete()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/data/answer-options/{uuid}")
                        .queryParam("deletedBy", deletedBy)
                        .build(uuid))
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    @Override
    public long countByQuestionUuid(UUID questionUuid) {
        log.debug("Calling adaptor: countAnswerOptionsByQuestionUuid={}", questionUuid);

        Long count = webClient.get()
                .uri("/api/data/answer-options/question/{questionUuid}/count", questionUuid)
                .retrieve()
                .bodyToMono(Long.class)
                .block();

        return count != null ? count : 0L;
    }
}
