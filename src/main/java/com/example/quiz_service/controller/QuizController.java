package com.example.quiz_service.controller;

import com.example.quiz_service.dto.request.CreateQuizRequest;
import com.example.quiz_service.dto.request.UpdateQuizRequest;
import com.example.quiz_service.util.enums.QuizStatus;
import com.example.quiz_service.util.enums.QuizType;
import com.example.quiz_service.dto.*;
import com.example.quiz_service.service.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @GetMapping
    public ResponseEntity<Page<QuizDTO>> getAllQuizzes(Pageable pageable) {
        log.debug("GET /api/quizzes - Getting all quizzes");
        Page<QuizDTO> quizzes = quizService.getAllQuizzes(pageable);
        return ResponseEntity.ok(quizzes);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<Page<QuizDTO>> getQuizzesByStatus(
            @PathVariable QuizStatus status,
            Pageable pageable) {
        log.debug("GET /api/quizzes/status/{} - Getting quizzes by status", status);
        Page<QuizDTO> quizzes = quizService.getQuizzesByStatus(status, pageable);
        return ResponseEntity.ok(quizzes);
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<Page<QuizDTO>> getQuizzesByType(
            @PathVariable QuizType type,
            Pageable pageable) {
        log.debug("GET /api/quizzes/type/{} - Getting quizzes by type", type);
        Page<QuizDTO> quizzes = quizService.getQuizzesByType(type, pageable);
        return ResponseEntity.ok(quizzes);
    }

    @GetMapping("/my-quizzes")
    public ResponseEntity<Page<QuizDTO>> getMyQuizzes(
            @AuthenticationPrincipal Jwt jwt,
            Pageable pageable) {
        UUID userId = UUID.fromString(jwt.getSubject());
        log.debug("GET /api/quizzes/my-quizzes - Getting quizzes for user: {}", userId);
        Page<QuizDTO> quizzes = quizService.getQuizzesByCreator(userId, pageable);
        return ResponseEntity.ok(quizzes);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<QuizDTO>> searchQuizzes(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) QuizType type,
            @RequestParam(required = false) QuizStatus status,
            Pageable pageable) {
        log.debug("GET /api/quizzes/search - Searching quizzes");
        Page<QuizDTO> quizzes = quizService.searchQuizzes(title, type, status, pageable);
        return ResponseEntity.ok(quizzes);
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<QuizDetailDTO> getQuizByUuid(@PathVariable UUID uuid) {
        log.debug("GET /api/quizzes/{} - Getting quiz details", uuid);
        QuizDetailDTO quiz = quizService.getQuizByUuid(uuid);
        return ResponseEntity.ok(quiz);
    }

    @PostMapping
    public ResponseEntity<QuizDTO> createQuiz(
            @Valid @RequestBody CreateQuizRequest request,
            @AuthenticationPrincipal Jwt jwt) {
//        UUID userId = UUID.fromString(jwt.getSubject());
        UUID userId = UUID.randomUUID();
//        log.info("POST /api/quizzes - Creating quiz by user: {}", userId);
        QuizDTO quiz = quizService.createQuiz(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(quiz);
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<QuizDTO> updateQuiz(
            @PathVariable UUID uuid,
            @Valid @RequestBody UpdateQuizRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        log.info("PUT /api/quizzes/{} - Updating quiz by user: {}", uuid, userId);
        QuizDTO quiz = quizService.updateQuiz(uuid, request, userId);
        return ResponseEntity.ok(quiz);
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<Void> deleteQuiz(
            @PathVariable UUID uuid,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        log.info("DELETE /api/quizzes/{} - Deleting quiz by user: {}", uuid, userId);
        quizService.deleteQuiz(uuid, userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{uuid}/publish")
    public ResponseEntity<QuizDTO> publishQuiz(
            @PathVariable UUID uuid,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        log.info("POST /api/quizzes/{}/publish - Publishing quiz by user: {}", uuid, userId);
        QuizDTO quiz = quizService.publishQuiz(uuid, userId);
        return ResponseEntity.ok(quiz);
    }
}

