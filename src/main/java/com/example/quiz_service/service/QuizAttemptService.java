package com.example.quiz_service.service;

import com.example.quiz_service.client.QuizAdaptorClient;
import com.example.quiz_service.domain.*;
import com.example.quiz_service.dto.*;
import com.example.quiz_service.dto.request.CompleteQuizAttemptRequest;
import com.example.quiz_service.dto.request.StartQuizAttemptRequest;
import com.example.quiz_service.dto.request.SubmitAnswerRequest;
import com.example.quiz_service.exception.ResourceNotFoundException;
import com.example.quiz_service.util.enums.AttemptStatus;
import com.example.quiz_service.util.enums.QuizStatus;
import com.example.quiz_service.util.enums.QuizType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuizAttemptService {

    private final QuizAdaptorClient adaptorClient;
    private final FactGenerationService factGenerationService;

    public QuizAttemptDTO startQuizAttempt(StartQuizAttemptRequest request) {
        log.info("Starting quiz attempt for quiz: {} by: {}", request.getQuizUuid(), request.getNickname());

        Quiz quiz = adaptorClient.getQuizPort().findByUuid(request.getQuizUuid())
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with UUID: " + request.getQuizUuid()));

        if (quiz.getStatus() != QuizStatus.PUBLISHED) {
            throw new IllegalStateException("Quiz is not published");
        }

        // Check max attempts if set
        if (quiz.getMaxAttempts() != null) {
            List<QuizAttempt> previousAttempts = adaptorClient.getQuizAttemptPort()
                    .findByQuizUuidAndStatus(request.getQuizUuid(), AttemptStatus.COMPLETED);

            long completedAttempts = previousAttempts.stream()
                    .filter(a -> a.getNickname().equals(request.getNickname()))
                    .count();

            if (completedAttempts >= quiz.getMaxAttempts()) {
                throw new IllegalStateException("Maximum attempts reached for this quiz");
            }
        }

        long questionCount = adaptorClient.getQuestionPort().countByQuizUuid(request.getQuizUuid());

        QuizAttempt attempt = QuizAttempt.builder()
                .uuid(UUID.randomUUID())
                .quizId(quiz.getId())
                .nickname(request.getNickname())
                .status(AttemptStatus.IN_PROGRESS)
                .totalQuestions((int) questionCount)
                .startedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        QuizAttempt savedAttempt = adaptorClient.getQuizAttemptPort().save(attempt);

        return mapToDTO(savedAttempt, quiz);
    }

    public QuizAttemptResultDTO completeQuizAttempt(CompleteQuizAttemptRequest request) {
        log.info("Completing quiz attempt: {}", request.getAttemptUuid());

        QuizAttempt attempt = adaptorClient.getQuizAttemptPort().findByUuid(request.getAttemptUuid())
                .orElseThrow(() -> new ResourceNotFoundException("Quiz attempt not found"));

        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new IllegalStateException("Quiz attempt is not in progress");
        }

        Quiz quiz = adaptorClient.getQuizPort().findByUuid(
                        UUID.fromString(String.valueOf(attempt.getQuizId())))
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));

        List<Question> questions = adaptorClient.getQuestionPort().findByQuizUuid(quiz.getUuid());

        // Process responses
        List<QuizResponse> responses = new ArrayList<>();
        int correctAnswers = 0;
        BigDecimal totalPoints = BigDecimal.ZERO;

        for (SubmitAnswerRequest answerRequest : request.getResponses()) {
            Question question = questions.stream()
                    .filter(q -> q.getUuid().equals(answerRequest.getQuestionUuid()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

            QuizResponse response = processAnswer(attempt, question, answerRequest, quiz.getQuizType());
            responses.add(response);

            if (response.getIsCorrect()) {
                correctAnswers++;
            }

            if (response.getPointsEarned() != null) {
                totalPoints = totalPoints.add(response.getPointsEarned());
            }
        }

        // Save all responses
        adaptorClient.getQuizResponsePort().saveAll(responses);

        // Calculate score
        BigDecimal score = calculateScore(totalPoints, questions, quiz.getQuizType());

        // Update attempt
        attempt.setCorrectAnswers(correctAnswers);
        attempt.setScore(score);
        attempt.setStatus(AttemptStatus.COMPLETED);
        attempt.setCompletedAt(LocalDateTime.now());

        if (attempt.getStartedAt() != null) {
            long timeSpent = java.time.Duration.between(attempt.getStartedAt(), attempt.getCompletedAt()).getSeconds();
            attempt.setTimeSpent((int) timeSpent);
        }

        // Generate fact for surveys
        if (quiz.getQuizType() == QuizType.SURVEY && quiz.getGenerateFact()) {
            String fact = factGenerationService.generateFact(responses, questions);
            attempt.setGeneratedFact(fact);
        }

        QuizAttempt completedAttempt = adaptorClient.getQuizAttemptPort().save(attempt);

        // Build result
        return buildAttemptResult(completedAttempt, quiz, responses, questions);
    }

    public QuizAttemptResultDTO getAttemptResult(UUID attemptUuid) {
        log.debug("Getting attempt result: {}", attemptUuid);

        QuizAttempt attempt = adaptorClient.getQuizAttemptPort().findByUuid(attemptUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz attempt not found"));

        Quiz quiz = adaptorClient.getQuizPort().findByUuid(
                        UUID.fromString(String.valueOf(attempt.getQuizId())))
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));

        List<QuizResponse> responses = adaptorClient.getQuizResponsePort().findByAttemptId(attempt.getId());
        List<Question> questions = adaptorClient.getQuestionPort().findByQuizUuid(quiz.getUuid());

        return buildAttemptResult(attempt, quiz, responses, questions);
    }

    public Page<QuizAttemptDTO> getAttemptsByQuizUuid(UUID quizUuid, Pageable pageable) {
        log.debug("Getting attempts for quiz: {}", quizUuid);

        Quiz quiz = adaptorClient.getQuizPort().findByUuid(quizUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));

        return adaptorClient.getQuizAttemptPort().findByQuizUuid(quizUuid, pageable)
                .map(attempt -> mapToDTO(attempt, quiz));
    }

    public List<QuizAttemptDTO> getAttemptsByNickname(String nickname) {
        log.debug("Getting attempts for nickname: {}", nickname);

        List<QuizAttempt> attempts = adaptorClient.getQuizAttemptPort().findByNickname(nickname);

        return attempts.stream()
                .map(attempt -> {
                    Quiz quiz = adaptorClient.getQuizPort().findByUuid(
                                    UUID.fromString(String.valueOf(attempt.getQuizId())))
                            .orElse(null);
                    return mapToDTO(attempt, quiz);
                })
                .collect(Collectors.toList());
    }

    private QuizResponse processAnswer(QuizAttempt attempt, Question question,
                                       SubmitAnswerRequest answerRequest, QuizType quizType) {
        QuizResponse response = QuizResponse.builder()
                .attemptId(attempt.getId())
                .questionId(question.getId())
                .timeSpent(answerRequest.getTimeSpent())
                .createdAt(LocalDateTime.now())
                .build();

        if (quizType == QuizType.GAMING_STATION) {
            // For gaming station, check correct answer
            if (answerRequest.getAnswerOptionUuid() != null) {
                AnswerOption selectedOption = adaptorClient.getAnswerOptionPort()
                        .findByUuid(answerRequest.getAnswerOptionUuid())
                        .orElseThrow(() -> new ResourceNotFoundException("Answer option not found"));

                response.setAnswerOptionId(selectedOption.getId());
                response.setIsCorrect(selectedOption.getIsCorrect());

                if (selectedOption.getIsCorrect()) {
                    response.setPointsEarned(BigDecimal.valueOf(question.getPoints()));
                } else {
                    response.setPointsEarned(BigDecimal.ZERO);
                }
            } else if (answerRequest.getAnswerText() != null) {
                // For short answer, store text (correctness checked manually or by algorithm)
                response.setAnswerText(answerRequest.getAnswerText());
                response.setIsCorrect(false); // Default, needs manual checking
                response.setPointsEarned(BigDecimal.ZERO);
            }
        } else {
            // For survey, just record the response
            if (answerRequest.getAnswerOptionUuid() != null) {
                AnswerOption selectedOption = adaptorClient.getAnswerOptionPort()
                        .findByUuid(answerRequest.getAnswerOptionUuid())
                        .orElseThrow(() -> new ResourceNotFoundException("Answer option not found"));

                response.setAnswerOptionId(selectedOption.getId());
            }

            if (answerRequest.getAnswerText() != null) {
                response.setAnswerText(answerRequest.getAnswerText());
            }

            response.setIsCorrect(true); // Surveys don't have right/wrong
            response.setPointsEarned(BigDecimal.ZERO);
        }

        return response;
    }

    private BigDecimal calculateScore(BigDecimal totalPoints, List<Question> questions, QuizType quizType) {
        if (quizType == QuizType.SURVEY) {
            return BigDecimal.ZERO;
        }

        int maxPoints = questions.stream()
                .mapToInt(q -> q.getPoints() != null ? q.getPoints() : 0)
                .sum();

        if (maxPoints == 0) {
            return BigDecimal.ZERO;
        }

        // Calculate percentage
        return totalPoints
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(maxPoints), 2, RoundingMode.HALF_UP);
    }

    private QuizAttemptResultDTO buildAttemptResult(QuizAttempt attempt, Quiz quiz,
                                                    List<QuizResponse> responses, List<Question> questions) {
        List<QuestionResultDTO> questionResults = new ArrayList<>();

        for (QuizResponse response : responses) {
            Question question = questions.stream()
                    .filter(q -> q.getId().equals(response.getQuestionId()))
                    .findFirst()
                    .orElse(null);

            if (question == null) continue;

            AnswerOption selectedOption = null;
            if (response.getAnswerOptionId() != null) {
                selectedOption = adaptorClient.getAnswerOptionPort()
                        .findByQuestionUuid(question.getUuid())
                        .stream()
                        .filter(opt -> opt.getId().equals(response.getAnswerOptionId()))
                        .findFirst()
                        .orElse(null);
            }

            String correctAnswerContent = null;
            if (quiz.getShowCorrectAnswers() && quiz.getQuizType() == QuizType.GAMING_STATION) {
                List<AnswerOption> correctOptions = adaptorClient.getAnswerOptionPort()
                        .findCorrectAnswersByQuestionId(question.getId());

                if (!correctOptions.isEmpty()) {
                    correctAnswerContent = correctOptions.stream()
                            .map(AnswerOption::getContent)
                            .collect(Collectors.joining(", "));
                }
            }

            QuestionResultDTO questionResult = QuestionResultDTO.builder()
                    .questionUuid(question.getUuid())
                    .questionContent(question.getContent())
                    .selectedAnswerUuid(selectedOption != null ? selectedOption.getUuid() : null)
                    .selectedAnswerContent(selectedOption != null ? selectedOption.getContent() : null)
                    .answerText(response.getAnswerText())
                    .isCorrect(response.getIsCorrect())
                    .pointsEarned(response.getPointsEarned())
                    .timeSpent(response.getTimeSpent())
                    .correctAnswerContent(correctAnswerContent)
                    .build();

            questionResults.add(questionResult);
        }

        // Check if passed (for gaming station)
        Boolean passed = null;
        if (quiz.getQuizType() == QuizType.GAMING_STATION) {
            // Assume 70% is passing (can be configured in quiz settings)
            passed = attempt.getScore() != null && attempt.getScore().compareTo(BigDecimal.valueOf(70)) >= 0;
        }

        return QuizAttemptResultDTO.builder()
                .attemptUuid(attempt.getUuid())
                .nickname(attempt.getNickname())
                .score(attempt.getScore())
                .correctAnswers(attempt.getCorrectAnswers())
                .totalQuestions(attempt.getTotalQuestions())
                .timeSpent(attempt.getTimeSpent())
                .generatedFact(attempt.getGeneratedFact())
                .passed(passed)
                .questionResults(questionResults)
                .build();
    }

    private QuizAttemptDTO mapToDTO(QuizAttempt attempt, Quiz quiz) {
        return QuizAttemptDTO.builder()
                .uuid(attempt.getUuid())
                .quizUuid(quiz != null ? quiz.getUuid() : null)
                .quizTitle(quiz != null ? quiz.getTitle() : null)
                .nickname(attempt.getNickname())
                .status(attempt.getStatus())
                .score(attempt.getScore())
                .correctAnswers(attempt.getCorrectAnswers())
                .totalQuestions(attempt.getTotalQuestions())
                .timeSpent(attempt.getTimeSpent())
                .generatedFact(attempt.getGeneratedFact())
                .startedAt(attempt.getStartedAt())
                .completedAt(attempt.getCompletedAt())
                .build();
    }
}

