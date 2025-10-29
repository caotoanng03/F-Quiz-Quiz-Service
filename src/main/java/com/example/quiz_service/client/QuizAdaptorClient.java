package com.example.quiz_service.client;


import com.example.quiz_service.client.impl.*;
import com.example.quiz_service.port.*;
import lombok.Getter;
import org.springframework.stereotype.Component;

@Component
@Getter
public class QuizAdaptorClient {

    private final QuizPort quizPort;
    private final QuestionPort questionPort;
    private final AnswerOptionPort answerOptionPort;
    private final QuizAttemptPort quizAttemptPort;
    private final QuizResponsePort quizResponsePort;

    public QuizAdaptorClient(
            QuizPortImpl quizPort,
            QuestionPortImpl questionPort,
            AnswerOptionPortImpl answerOptionPort,
            QuizAttemptPortImpl quizAttemptPort,
            QuizResponsePortImpl quizResponsePort) {
        this.quizPort = quizPort;
        this.questionPort = questionPort;
        this.answerOptionPort = answerOptionPort;
        this.quizAttemptPort = quizAttemptPort;
        this.quizResponsePort = quizResponsePort;
    }
}
