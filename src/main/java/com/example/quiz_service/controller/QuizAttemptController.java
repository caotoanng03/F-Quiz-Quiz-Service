package com.example.quiz_service.controller;

import com.example.quiz_service.dto.*;
import com.example.quiz_service.dto.request.CompleteQuizAttemptRequest;
import com.example.quiz_service.dto.request.StartQuizAttemptRequest;
import com.example.quiz_service.service.QuizAttemptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/attempts")
@RequiredArgsConstructor
public class QuizAttemptController {

    private final QuizAttemptService attemptService;

    @PostMapping("/start")
    public ResponseEntity<QuizAttemptDTO> startQuizAttempt(
            @Valid @RequestBody StartQuizAttemptRequest request) {
        log.info("POST /api/attempts/start - Starting quiz attempt for: {}", request.getNickname());
        QuizAttemptDTO attempt = attemptService.startQuizAttempt(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(attempt);
    }

    @PostMapping("/complete")
    public ResponseEntity<QuizAttemptResultDTO> completeQuizAttempt(
            @Valid @RequestBody CompleteQuizAttemptRequest request) {
        log.info("POST /api/attempts/complete - Completing quiz attempt: {}", request.getAttemptUuid());
        QuizAttemptResultDTO result = attemptService.completeQuizAttempt(request);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{attemptUuid}/result")
    public ResponseEntity<QuizAttemptResultDTO> getAttemptResult(@PathVariable UUID attemptUuid) {
        log.debug("GET /api/attempts/{}/result - Getting attempt result", attemptUuid);
        QuizAttemptResultDTO result = attemptService.getAttemptResult(attemptUuid);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/quiz/{quizUuid}")
    public ResponseEntity<Page<QuizAttemptDTO>> getAttemptsByQuiz(
            @PathVariable UUID quizUuid,
            Pageable pageable) {
        log.debug("GET /api/attempts/quiz/{} - Getting attempts for quiz", quizUuid);
        Page<QuizAttemptDTO> attempts = attemptService.getAttemptsByQuizUuid(quizUuid, pageable);
        return ResponseEntity.ok(attempts);
    }

    @GetMapping("/nickname/{nickname}")
    public ResponseEntity<List<QuizAttemptDTO>> getAttemptsByNickname(@PathVariable String nickname) {
        log.debug("GET /api/attempts/nickname/{} - Getting attempts for nickname", nickname);
        List<QuizAttemptDTO> attempts = attemptService.getAttemptsByNickname(nickname);
        return ResponseEntity.ok(attempts);
    }
}
