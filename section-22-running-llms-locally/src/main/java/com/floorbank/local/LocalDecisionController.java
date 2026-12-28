package com.floorbank.local;

import java.util.Map;

import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.decision.DecisionResponse;
import org.springframework.ai.decision.answer.YesNoAnswer;
import org.springframework.ai.decision.question.YesNoQuestion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LocalDecisionController {

    // d1-omni:600m in Ollama: a small model trained to answer questions, not to chat
    private final DecisionModel decisionModel;

    public LocalDecisionController(DecisionModel decisionModel) {
        this.decisionModel = decisionModel;
    }

    @GetMapping("/local/decide")
    public Decision decide(@RequestParam String customer, @RequestParam String message) {
        long start = System.currentTimeMillis();
        DecisionResponse response = decisionModel.call(message, Map.of(
                "human", YesNoQuestion.of("Does this message need a human support agent?"),
                "angry", YesNoQuestion.of("Is the customer angry or upset?")));
        long millis = System.currentTimeMillis() - start;

        return new Decision(customer, answer(response.getYesNo("human")), answer(response.getYesNo("angry")), millis);
    }

    private static Answer answer(YesNoAnswer yesNo) {
        return new Answer(yesNo.isYes(), Math.round(yesNo.getProbability() * 1000) / 1000.0);
    }

    public record Answer(boolean yes, double probability) {
    }

    public record Decision(String customer, Answer needsHuman, Answer angry, long millis) {
    }
}
