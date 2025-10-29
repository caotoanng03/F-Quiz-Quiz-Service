package com.example.quiz_service.controller;

import com.example.quiz_service.dto.AnswerOptionDTO;
import com.example.quiz_service.dto.request.CreateAnswerOptionRequest;
import com.example.quiz_service.dto.request.UpdateAnswerOptionRequest;
import com.example.quiz_service.service.AnswerOptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/questions/{questionUuid}/answer-options")
@RequiredArgsConstructor
public class AnswerOptionController {

    private final AnswerOptionService answerOptionService;

    @GetMapping
    public ResponseEntity<List<AnswerOptionDTO>> getAnswerOptions(@PathVariable UUID questionUuid) {
        log.debug("GET /api/questions/{}/answer-options - Getting answer options", questionUuid);
        List<AnswerOptionDTO> options = answerOptionService.getAnswerOptionsByQuestionUuid(questionUuid);
        return ResponseEntity.ok(options);
    }

    @GetMapping("/{optionUuid}")
    public ResponseEntity<AnswerOptionDTO> getAnswerOption(
            @PathVariable UUID questionUuid,
            @PathVariable UUID optionUuid) {
        log.debug("GET /api/questions/{}/answer-options/{} - Getting answer option", questionUuid, optionUuid);
        AnswerOptionDTO option = answerOptionService.getAnswerOptionByUuid(optionUuid);
        return ResponseEntity.ok(option);
    }

    @PostMapping
    public ResponseEntity<AnswerOptionDTO> createAnswerOption(
            @PathVariable UUID questionUuid,
            @Valid @RequestBody CreateAnswerOptionRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        log.info("POST /api/questions/{}/answer-options - Creating answer option", questionUuid);
        AnswerOptionDTO option = answerOptionService.createAnswerOption(questionUuid, request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(option);
    }

    @PutMapping("/{optionUuid}")
    public ResponseEntity<AnswerOptionDTO> updateAnswerOption(
            @PathVariable UUID questionUuid,
            @PathVariable UUID optionUuid,
            @Valid @RequestBody UpdateAnswerOptionRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        log.info("PUT /api/questions/{}/answer-options/{} - Updating answer option", questionUuid, optionUuid);
        AnswerOptionDTO option = answerOptionService.updateAnswerOption(optionUuid, request, userId);
        return ResponseEntity.ok(option);
    }

    @DeleteMapping("/{optionUuid}")
    public ResponseEntity<Void> deleteAnswerOption(
            @PathVariable UUID questionUuid,
            @PathVariable UUID optionUuid,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        log.info("DELETE /api/questions/{}/answer-options/{} - Deleting answer option", questionUuid, optionUuid);
        answerOptionService.deleteAnswerOption(optionUuid, userId);
        return ResponseEntity.noContent().build();
    }
}
