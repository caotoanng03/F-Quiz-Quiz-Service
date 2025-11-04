package com.example.quiz_service.service;

import com.example.quiz_service.client.QuizAdaptorClient;
import com.example.quiz_service.domain.*;
import com.example.quiz_service.dto.*;
import com.example.quiz_service.dto.request.CreateQuizRequest;
import com.example.quiz_service.dto.request.UpdateQuizRequest;
import com.example.quiz_service.exception.ResourceNotFoundException;
import com.example.quiz_service.util.enums.QuizStatus;
import com.example.quiz_service.util.enums.QuizType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizAdaptorClient adaptorClient;

    public Page<QuizDTO> getAllQuizzes(Pageable pageable) {
        log.debug("Getting all quizzes, page={}", pageable.getPageNumber());

        return adaptorClient.getQuizPort().findAll(pageable)
                .map(this::mapToDTO);
    }

    public Page<QuizDTO> getQuizzesByStatus(QuizStatus status, Pageable pageable) {
        log.debug("Getting quizzes by status={}", status);

        return adaptorClient.getQuizPort().findByStatus(status, pageable)
                .map(this::mapToDTO);
    }

    public Page<QuizDTO> getQuizzesByType(QuizType type, Pageable pageable) {
        log.debug("Getting quizzes by type={}", type);

        return adaptorClient.getQuizPort().findByType(type, pageable)
                .map(this::mapToDTO);
    }

    public Page<QuizDTO> getQuizzesByCreator(UUID creatorId, Pageable pageable) {
        log.debug("Getting quizzes by creator={}", creatorId);

        return adaptorClient.getQuizPort().findByCreator(creatorId, pageable)
                .map(this::mapToDTO);
    }

    public QuizDetailDTO getQuizByUuid(UUID uuid) {
        log.debug("Getting quiz by uuid={}", uuid);

        Quiz quiz = adaptorClient.getQuizPort().findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with UUID: " + uuid));

        var questions = adaptorClient.getQuestionPort().findByQuizUuid(uuid);

        return QuizDetailDTO.builder()
                .quiz(mapToDTO(quiz))
                .questions(questions.stream()
                        .map(this::mapQuestionToDTO)
                        .collect(Collectors.toList()))
                .build();
    }

    public QuizDTO createQuiz(CreateQuizRequest request, UUID creatorId) {
        log.info("Creating quiz: {} by user: {}", request.getTitle(), creatorId);

        Quiz quiz = Quiz.builder()
                .uuid(UUID.randomUUID())
                .title(request.getTitle())
                .description(request.getDescription())
                .duration(request.getDuration())
                .difficulty(request.getDifficulty())
                .quizType(request.getQuizType())
                .maxAttempts(request.getMaxAttempts())
                .showCorrectAnswers(request.getShowCorrectAnswers())
                .shuffleQuestions(request.getShuffleQuestions())
                .shuffleOptions(request.getShuffleOptions())
                .generateFact(request.getGenerateFact())
                .status(QuizStatus.DRAFT)
                .createdBy(creatorId)
                .createdAt(LocalDateTime.now())
                .build();

        Quiz savedQuiz = adaptorClient.getQuizPort().save(quiz);

        return mapToDTO(savedQuiz);
    }

    public QuizDTO updateQuiz(UUID uuid, UpdateQuizRequest request, UUID modifierId) {
        log.info("Updating quiz: {} by user: {}", uuid, modifierId);

        Quiz quiz = adaptorClient.getQuizPort().findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with UUID: " + uuid));

        if (quiz.isDeleted()) {
            throw new IllegalStateException("Cannot update deleted quiz");
        }

        // Update fields
        if (request.getTitle() != null) quiz.setTitle(request.getTitle());
        if (request.getDescription() != null) quiz.setDescription(request.getDescription());
        if (request.getDuration() != null) quiz.setDuration(request.getDuration());
        if (request.getDifficulty() != null) quiz.setDifficulty(request.getDifficulty());
        if (request.getMaxAttempts() != null) quiz.setMaxAttempts(request.getMaxAttempts());
        if (request.getShowCorrectAnswers() != null) quiz.setShowCorrectAnswers(request.getShowCorrectAnswers());
        if (request.getShuffleQuestions() != null) quiz.setShuffleQuestions(request.getShuffleQuestions());
        if (request.getShuffleOptions() != null) quiz.setShuffleOptions(request.getShuffleOptions());
        if (request.getGenerateFact() != null) quiz.setGenerateFact(request.getGenerateFact());
        if (request.getStatus() != null) quiz.setStatus(request.getStatus());

        quiz.setModifiedBy(modifierId);
        quiz.setModifiedAt(LocalDateTime.now());

        Quiz updatedQuiz = adaptorClient.getQuizPort().save(quiz);

        return mapToDTO(updatedQuiz);
    }

    public void deleteQuiz(UUID uuid, UUID deletedBy) {
        log.info("Deleting quiz: {} by user: {}", uuid, deletedBy);

        Quiz quiz = adaptorClient.getQuizPort().findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with UUID: " + uuid));

        adaptorClient.getQuizPort().deleteByUuid(uuid, deletedBy);
    }

    public QuizDTO publishQuiz(UUID uuid, UUID modifierId) {
        log.info("Publishing quiz: {}", uuid);

        Quiz quiz = adaptorClient.getQuizPort().findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with UUID: " + uuid));

        long questionCount = adaptorClient.getQuestionPort().countByQuizUuid(uuid);

        if (questionCount == 0) {
            throw new IllegalStateException("Cannot publish quiz without questions");
        }

        quiz.setStatus(QuizStatus.PUBLISHED);
        quiz.setModifiedBy(modifierId);
        quiz.setModifiedAt(LocalDateTime.now());

        Quiz publishedQuiz = adaptorClient.getQuizPort().save(quiz);

        return mapToDTO(publishedQuiz);
    }

    public Page<QuizDTO> searchQuizzes(String title, QuizType type, QuizStatus status, Pageable pageable) {
        log.debug("Searching quizzes: title={}, type={}, status={}", title, type, status);

        return adaptorClient.getQuizPort().search(title, type, status, pageable)
                .map(this::mapToDTO);
    }

    private QuizDTO mapToDTO(Quiz quiz) {
//        long questionCount = adaptorClient.getQuestionPort().countByQuizUuid(quiz.getUuid());
//        long totalAttempts = adaptorClient.getQuizAttemptPort().countByQuizUuid(quiz.getUuid());
        long questionCount = 1;
        long totalAttempts = 1;

        return QuizDTO.builder()
                .uuid(quiz.getUuid())
                .title(quiz.getTitle())
                .description(quiz.getDescription())
                .duration(quiz.getDuration())
                .difficulty(quiz.getDifficulty())
                .quizType(quiz.getQuizType())
                .maxAttempts(quiz.getMaxAttempts())
                .showCorrectAnswers(quiz.getShowCorrectAnswers())
                .shuffleQuestions(quiz.getShuffleQuestions())
                .shuffleOptions(quiz.getShuffleOptions())
                .generateFact(quiz.getGenerateFact())
                .status(quiz.getStatus())
                .questionCount((int) questionCount)
                .totalAttempts(totalAttempts)
                .createdBy(quiz.getCreatedBy())
                .createdAt(quiz.getCreatedAt())
                .modifiedAt(quiz.getModifiedAt())
                .build();
    }

    private QuestionDTO mapQuestionToDTO(Question question) {
        var answerOptions = adaptorClient.getAnswerOptionPort().findByQuestionUuid(question.getUuid());

        return QuestionDTO.builder()
                .uuid(question.getUuid())
                .content(question.getContent())
                .type(question.getType())
                .order(question.getOrder())
                .points(question.getPoints())
                .timeLimit(question.getTimeLimit())
                .status(question.getStatus())
                .answerOptions(answerOptions.stream()
                        .map(this::mapAnswerOptionToDTO)
                        .collect(Collectors.toList()))
                .build();
    }

    private AnswerOptionDTO mapAnswerOptionToDTO(AnswerOption option) {
        return AnswerOptionDTO.builder()
                .uuid(option.getUuid())
                .content(option.getContent())
                .isCorrect(option.getIsCorrect())
                .order(option.getOrder())
                .status(option.getStatus())
                .build();
    }
}
