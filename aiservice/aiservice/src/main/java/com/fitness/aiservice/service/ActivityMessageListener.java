package com.fitness.aiservice.service;

import com.fitness.aiservice.model.Activity;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActivityMessageListener {

    private final ActivityAIService activityAIService;

    @RabbitListener(queues = "${rabbitmq.queue.name}")
    public void processActivity(Activity activity) {
        System.out.println("AI service received activity: " + activity.getId());
        try {
            activityAIService.generateRecommendation(activity);
            System.out.println("Recommendation saved for activity: " + activity.getId());
        } catch (Exception e) {
            System.err.println("Gemini step failed: " + e.getMessage());
        }
    }
}