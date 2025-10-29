package com.example.quiz_service.dto;

import com.example.quiz_service.util.enums.QuestionStatus;
import com.example.quiz_service.util.enums.QuestionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuestionDTO {
    private UUID uuid;
    private String content;
    private QuestionType type;
    private Integer order;
    private Integer points;
    private Integer timeLimit;
    private QuestionStatus status;
    private List<AnswerOptionDTO> answerOptions;
}

