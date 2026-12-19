package com.fitness.aiservice.service;

import com.fitness.aiservice.model.Activity;
import com.fitness.aiservice.model.Recommendation;
import com.fitness.aiservice.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityAIService {

    private final GeminiService geminiService;
    private final RecommendationRepository recommendationRepository;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public Recommendation generateRecommendation(Activity activity) {
        String aiResponse = geminiService.getAnswer(createPrompt(activity));
        JsonNode root = jsonMapper.readTree(aiResponse);

        Recommendation recommendation = Recommendation.builder()
                .activityId(activity.getId())
                .userId(activity.getUserId())
                .activityType(activity.getType())
                .recommendation(root.path("recommendation").textValue())
                .improvements(toList(root.path("improvements")))
                .suggestions(toList(root.path("suggestions")))
                .safety(toList(root.path("safety")))
                .build();

        return recommendationRepository.save(recommendation);
    }

    private String createPrompt(Activity a) {
        return """
                Analyze this fitness activity and reply ONLY with JSON in this exact shape:
                {"recommendation": "short summary", "improvements": ["..."], "suggestions": ["..."], "safety": ["..."]}

                Activity type: %s
                Duration (minutes): %s
                Calories burned: %s
                Extra metrics: %s
                """.formatted(a.getType(), a.getDuration(), a.getCaloriesBurned(), a.getAdditionalMetrics());
    }

    private List<String> toList(JsonNode node) {
        List<String> list = new ArrayList<>();
        for (JsonNode item : node) {
            list.add(item.textValue());
        }
        return list;
    }
}