package com.example.quiz_service.dto.request;

import com.example.quiz_service.util.enums.QuestionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateQuestionRequest {
    @NotBlank(message = "Content is required")
    private String content;

    @NotNull(message = "Type is required")
    private QuestionType type;

    private Integer order;

    private Integer points = 1;

    private Integer timeLimit;

    private List<CreateAnswerOptionRequest> answerOptions;
}

