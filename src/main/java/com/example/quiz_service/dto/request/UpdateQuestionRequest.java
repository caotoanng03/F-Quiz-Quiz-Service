package com.example.quiz_service.dto.request;

import com.example.quiz_service.util.enums.QuestionStatus;
import com.example.quiz_service.util.enums.QuestionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateQuestionRequest {
    private String content;
    private QuestionType type;
    private Integer order;
    private Integer points;
    private Integer timeLimit;
    private QuestionStatus status;
}
