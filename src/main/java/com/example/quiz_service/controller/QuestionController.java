package com.example.quiz_service.controller;

import com.example.quiz_service.dto.request.CreateQuestionRequest;
import com.example.quiz_service.dto.QuestionDTO;
import com.example.quiz_service.dto.request.UpdateQuestionRequest;
import com.example.quiz_service.service.QuestionService;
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
@RequestMapping("/api/quizzes/{quizUuid}/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @GetMapping
    public ResponseEntity<List<QuestionDTO>> getQuestions(@PathVariable UUID quizUuid) {
        log.debug("GET /api/quizzes/{}/questions - Getting questions", quizUuid);
        List<QuestionDTO> questions = questionService.getQuestionsByQuizUuid(quizUuid);
        return ResponseEntity.ok(questions);
    }

    @GetMapping("/{questionUuid}")
    public ResponseEntity<QuestionDTO> getQuestion(
            @PathVariable UUID quizUuid,
            @PathVariable UUID questionUuid) {
        log.debug("GET /api/quizzes/{}/questions/{} - Getting question", quizUuid, questionUuid);
        QuestionDTO question = questionService.getQuestionByUuid(questionUuid);
        return ResponseEntity.ok(question);
    }

    @PostMapping
    public ResponseEntity<QuestionDTO> createQuestion(
            @PathVariable UUID quizUuid,
            @Valid @RequestBody CreateQuestionRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        log.info("POST /api/quizzes/{}/questions - Creating question", quizUuid);
        QuestionDTO question = questionService.createQuestion(quizUuid, request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(question);
    }

    @PutMapping("/{questionUuid}")
    public ResponseEntity<QuestionDTO> updateQuestion(
            @PathVariable UUID quizUuid,
            @PathVariable UUID questionUuid,
            @Valid @RequestBody UpdateQuestionRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        log.info("PUT /api/quizzes/{}/questions/{} - Updating question", quizUuid, questionUuid);
        QuestionDTO question = questionService.updateQuestion(questionUuid, request, userId);
        return ResponseEntity.ok(question);
    }

    @DeleteMapping("/{questionUuid}")
    public ResponseEntity<Void> deleteQuestion(
            @PathVariable UUID quizUuid,
            @PathVariable UUID questionUuid,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        log.info("DELETE /api/quizzes/{}/questions/{} - Deleting question", quizUuid, questionUuid);
        questionService.deleteQuestion(questionUuid, userId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/reorder")
    public ResponseEntity<Void> reorderQuestions(
            @PathVariable UUID quizUuid,
            @RequestBody List<UUID> questionUuids,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        log.info("PUT /api/quizzes/{}/questions/reorder - Reordering questions", quizUuid);
        questionService.reorderQuestions(quizUuid, questionUuids, userId);
        return ResponseEntity.ok().build();
    }
}
