package com.example.quiz_service.service;


import com.example.quiz_service.client.QuizAdaptorClient;
import com.example.quiz_service.domain.AnswerOption;
import com.example.quiz_service.util.enums.AnswerOptionStatus;
import com.example.quiz_service.domain.Question;
import com.example.quiz_service.dto.AnswerOptionDTO;
import com.example.quiz_service.dto.request.CreateAnswerOptionRequest;
import com.example.quiz_service.dto.request.UpdateAnswerOptionRequest;
import com.example.quiz_service.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnswerOptionService {

    private final QuizAdaptorClient adaptorClient;

    public List<AnswerOptionDTO> getAnswerOptionsByQuestionUuid(UUID questionUuid) {
        log.debug("Getting answer options for question: {}", questionUuid);

        List<AnswerOption> options = adaptorClient.getAnswerOptionPort().findByQuestionUuid(questionUuid);

        return options.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public AnswerOptionDTO getAnswerOptionByUuid(UUID uuid) {
        log.debug("Getting answer option by uuid: {}", uuid);

        AnswerOption option = adaptorClient.getAnswerOptionPort().findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Answer option not found with UUID: " + uuid));

        return mapToDTO(option);
    }

    public AnswerOptionDTO createAnswerOption(UUID questionUuid, CreateAnswerOptionRequest request, UUID creatorId) {
        log.info("Creating answer option for question: {}", questionUuid);

        Question question = adaptorClient.getQuestionPort().findByUuid(questionUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with UUID: " + questionUuid));

        AnswerOption option = AnswerOption.builder()
                .uuid(UUID.randomUUID())
                .questionId(question.getId())
                .content(request.getContent())
                .isCorrect(request.getIsCorrect())
                .order(request.getOrder())
                .status(AnswerOptionStatus.ACTIVE)
                .createdBy(creatorId)
                .createdAt(LocalDateTime.now())
                .build();

        AnswerOption savedOption = adaptorClient.getAnswerOptionPort().save(option);

        return mapToDTO(savedOption);
    }

    public AnswerOptionDTO updateAnswerOption(UUID uuid, UpdateAnswerOptionRequest request, UUID updaterId) {
        log.info("Updating answer option: {}", uuid);

        AnswerOption option = adaptorClient.getAnswerOptionPort().findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Answer option not found with UUID: " + uuid));

        if (option.isDeleted()) {
            throw new IllegalStateException("Cannot update deleted answer option");
        }

        // Update fields
        if (request.getContent() != null) option.setContent(request.getContent());
        if (request.getIsCorrect() != null) option.setIsCorrect(request.getIsCorrect());
        if (request.getOrder() != null) option.setOrder(request.getOrder());
        if (request.getStatus() != null) option.setStatus(request.getStatus());

        option.setUpdatedBy(updaterId);
        option.setUpdatedAt(LocalDateTime.now());

        AnswerOption updatedOption = adaptorClient.getAnswerOptionPort().save(option);

        return mapToDTO(updatedOption);
    }

    public void deleteAnswerOption(UUID uuid, UUID deletedBy) {
        log.info("Deleting answer option: {}", uuid);

        AnswerOption option = adaptorClient.getAnswerOptionPort().findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Answer option not found with UUID: " + uuid));

        adaptorClient.getAnswerOptionPort().deleteByUuid(uuid, deletedBy);
    }

    private AnswerOptionDTO mapToDTO(AnswerOption option) {
        return AnswerOptionDTO.builder()
                .uuid(option.getUuid())
                .content(option.getContent())
                .isCorrect(option.getIsCorrect())
                .order(option.getOrder())
                .status(option.getStatus())
                .build();
    }
}
