package com.floorbank.support.decision;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.decision.answer.ScoreAnswer;
import org.springframework.ai.decision.question.ScoreQuestion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UrgencyController {

    private static final ScoreQuestion URGENCY = ScoreQuestion.builder()
            .text("How urgent is the customer's problem?")
            .level("low", "A question or a small issue that can wait a few days")
            .level("medium", "A problem to handle within a day")
            .level("high", "Money is stuck or the customer cannot pay; handle within hours")
            .level("critical", "Fraud happening now, or the customer is stranded without money; act now")
            .build();

    private final DecisionModel decisionModel;

    public UrgencyController(DecisionModel decisionModel) {
        this.decisionModel = decisionModel;
    }

    @GetMapping("/decision/urgency")
    public Urgency urgency(@RequestParam String message) {
        ScoreAnswer answer = decisionModel.call(message, Map.of("urgency", URGENCY)).getScore("urgency");

        List<String> labels = URGENCY.getLevelLabels();
        Map<String, Double> probabilities = new LinkedHashMap<>();
        for (int i = 0; i < answer.getProbabilities().size(); i++) {
            probabilities.put(labels.get(i), round(answer.getProbabilities().get(i)));
        }
        return new Urgency(labels.get(answer.getNearestLevel()), round(answer.getValue()),
                labels.get(answer.getRoundedLevel()), probabilities);
    }

    private static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }

    public record Urgency(String level, double expected, String rounded, Map<String, Double> probabilities) {
    }
}
