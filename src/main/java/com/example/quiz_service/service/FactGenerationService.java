package com.example.quiz_service.service;

import com.example.quiz_service.domain.Question;
import com.example.quiz_service.domain.QuizResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class FactGenerationService {

    public String generateFact(List<QuizResponse> responses, List<Question> questions) {
        log.debug("Generating fact from {} responses", responses.size());

        // Simple fact generation based on most common traits
        // This is a basic implementation - you can make it more sophisticated

        Map<String, Integer> traitCounts = new HashMap<>();

        for (QuizResponse response : responses) {
            if (response.getAnswerText() != null) {
                // For text responses, use the text as a trait
                String trait = response.getAnswerText().trim();
                traitCounts.put(trait, traitCounts.getOrDefault(trait, 0) + 1);
            }
        }

        if (traitCounts.isEmpty()) {
            return "Thank you for completing this survey!";
        }

        // Find most common trait
        String dominantTrait = traitCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("unique");

        // Generate fact based on dominant trait
        return String.format("Based on your responses, you show a strong tendency towards being %s. " +
                        "This reflects your personality and preferences in various situations.",
                dominantTrait.toLowerCase());
    }

    public String generateFactFromTemplate(String template, Map<String, String> values) {
        String result = template;

        for (Map.Entry<String, String> entry : values.entrySet()) {
            result = result.replace("{" + entry.getKey() + "}", entry.getValue());
        }

        return result;
    }
}
