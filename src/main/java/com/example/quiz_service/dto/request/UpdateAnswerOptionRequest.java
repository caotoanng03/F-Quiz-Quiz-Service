package com.example.quiz_service.dto.request;

import com.example.quiz_service.util.enums.AnswerOptionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAnswerOptionRequest {
    private String content;
    private Boolean isCorrect;
    private Integer order;
    private AnswerOptionStatus status;
}
