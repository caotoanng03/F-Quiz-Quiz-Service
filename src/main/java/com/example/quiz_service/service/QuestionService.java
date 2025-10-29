package com.example.quiz_service.service;


import com.example.quiz_service.client.QuizAdaptorClient;
import com.example.quiz_service.domain.*;
import com.example.quiz_service.dto.*;
import com.example.quiz_service.dto.request.CreateAnswerOptionRequest;
import com.example.quiz_service.dto.request.CreateQuestionRequest;
import com.example.quiz_service.dto.request.UpdateQuestionRequest;
import com.example.quiz_service.exception.ResourceNotFoundException;
import com.example.quiz_service.util.enums.AnswerOptionStatus;
import com.example.quiz_service.util.enums.QuestionStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuizAdaptorClient adaptorClient;

    public List<QuestionDTO> getQuestionsByQuizUuid(UUID quizUuid) {
        log.debug("Getting questions for quiz: {}", quizUuid);

        List<Question> questions = adaptorClient.getQuestionPort().findByQuizUuid(quizUuid);

        return questions.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public QuestionDTO getQuestionByUuid(UUID uuid) {
        log.debug("Getting question by uuid: {}", uuid);

        Question question = adaptorClient.getQuestionPort().findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with UUID: " + uuid));

        return mapToDTO(question);
    }

    public QuestionDTO createQuestion(UUID quizUuid, CreateQuestionRequest request, UUID creatorId) {
        log.info("Creating question for quiz: {}", quizUuid);

        Quiz quiz = adaptorClient.getQuizPort().findByUuid(quizUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with UUID: " + quizUuid));

        if (quiz.isDeleted()) {
            throw new IllegalStateException("Cannot add questions to deleted quiz");
        }

        // Auto-assign order if not provided
        Integer order = request.getOrder();
        if (order == null) {
            Integer maxOrder = adaptorClient.getQuestionPort().findMaxOrderByQuizId(quiz.getId());
            order = maxOrder != null ? maxOrder + 1 : 1;
        }

        Question question = Question.builder()
                .uuid(UUID.randomUUID())
                .quizId(quiz.getId())
                .content(request.getContent())
                .type(request.getType())
                .order(order)
                .points(request.getPoints())
                .timeLimit(request.getTimeLimit())
                .status(QuestionStatus.ACTIVE)
                .createdBy(creatorId)
                .createdAt(LocalDateTime.now())
                .build();

        Question savedQuestion = adaptorClient.getQuestionPort().save(question);

        // Create answer options if provided
        if (request.getAnswerOptions() != null && !request.getAnswerOptions().isEmpty()) {
            List<AnswerOption> options = new ArrayList<>();
            int optionOrder = 1;

            for (CreateAnswerOptionRequest optionRequest : request.getAnswerOptions()) {
                AnswerOption option = AnswerOption.builder()
                        .uuid(UUID.randomUUID())
                        .questionId(savedQuestion.getId())
                        .content(optionRequest.getContent())
                        .isCorrect(optionRequest.getIsCorrect())
                        .order(optionRequest.getOrder() != null ? optionRequest.getOrder() : optionOrder++)
                        .status(AnswerOptionStatus.ACTIVE)
                        .createdBy(creatorId)
                        .createdAt(LocalDateTime.now())
                        .build();

                options.add(option);
            }

            adaptorClient.getAnswerOptionPort().saveAll(options);
        }

        return mapToDTO(adaptorClient.getQuestionPort().findByUuid(savedQuestion.getUuid()).get());
    }

    public QuestionDTO updateQuestion(UUID uuid, UpdateQuestionRequest request, UUID modifierId) {
        log.info("Updating question: {}", uuid);

        Question question = adaptorClient.getQuestionPort().findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with UUID: " + uuid));

        if (question.isDeleted()) {
            throw new IllegalStateException("Cannot update deleted question");
        }

        // Update fields
        if (request.getContent() != null) question.setContent(request.getContent());
        if (request.getType() != null) question.setType(request.getType());
        if (request.getOrder() != null) question.setOrder(request.getOrder());
        if (request.getPoints() != null) question.setPoints(request.getPoints());
        if (request.getTimeLimit() != null) question.setTimeLimit(request.getTimeLimit());
        if (request.getStatus() != null) question.setStatus(request.getStatus());

        question.setModifiedBy(modifierId);
        question.setModifiedAt(LocalDateTime.now());

        Question updatedQuestion = adaptorClient.getQuestionPort().save(question);

        return mapToDTO(updatedQuestion);
    }

    public void deleteQuestion(UUID uuid, UUID deletedBy) {
        log.info("Deleting question: {}", uuid);

        Question question = adaptorClient.getQuestionPort().findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with UUID: " + uuid));

        adaptorClient.getQuestionPort().deleteByUuid(uuid, deletedBy);
    }

    public void reorderQuestions(UUID quizUuid, List<UUID> questionUuids, UUID modifierId) {
        log.info("Reordering questions for quiz: {}", quizUuid);

        Quiz quiz = adaptorClient.getQuizPort().findByUuid(quizUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with UUID: " + quizUuid));

        for (int i = 0; i < questionUuids.size(); i++) {
            UUID questionUuid = questionUuids.get(i);
            Question question = adaptorClient.getQuestionPort().findByUuid(questionUuid)
                    .orElseThrow(() -> new ResourceNotFoundException("Question not found with UUID: " + questionUuid));

            if (!question.getQuizId().equals(quiz.getId())) {
                throw new IllegalArgumentException("Question does not belong to this quiz");
            }

            question.setOrder(i + 1);
            question.setModifiedBy(modifierId);
            question.setModifiedAt(LocalDateTime.now());

            adaptorClient.getQuestionPort().save(question);
        }
    }

    private QuestionDTO mapToDTO(Question question) {
        List<AnswerOption> options = adaptorClient.getAnswerOptionPort().findByQuestionUuid(question.getUuid());

        return QuestionDTO.builder()
                .uuid(question.getUuid())
                .content(question.getContent())
                .type(question.getType())
                .order(question.getOrder())
                .points(question.getPoints())
                .timeLimit(question.getTimeLimit())
                .status(question.getStatus())
                .answerOptions(options.stream()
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
