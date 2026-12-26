package com.floorbank.support.decision;

import java.util.List;

import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.decision.DecisionPrompt;
import org.springframework.ai.decision.DecisionResponse;
import org.springframework.ai.decision.answer.RefusalAnswer;
import org.springframework.ai.decision.question.YesNoQuestion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ConfidenceThresholdController {

    private static final YesNoQuestion LOST_CARD = YesNoQuestion.builder()
            .text("Is the customer reporting that their card is lost or stolen?")
            .build();

    private static final YesNoQuestion DOUBLE_CHARGE = YesNoQuestion.builder()
            .text("Is the customer saying that the same card purchase was charged twice?")
            .build();

    private static final Policy BLOCK_CARD = new Policy("block-card", 0.6, 0.2);
    private static final Policy REFUND = new Policy("refund-charge", 0.95, 0.1);

    private final DecisionModel decisionModel;

    public ConfidenceThresholdController(DecisionModel decisionModel) {
        this.decisionModel = decisionModel;
    }

    @GetMapping("/decision/threshold/route")
    public List<Outcome> route(@RequestParam String message) {
        return List.of(
                decide(message, "lostCard", LOST_CARD, BLOCK_CARD),
                decide(message, "doubleCharge", DOUBLE_CHARGE, REFUND));
    }

    private Outcome decide(String message, String name, YesNoQuestion question, Policy policy) {
        DecisionResponse response;
        try {
            response = decisionModel.call(DecisionPrompt.builder()
                    .text(message)
                    .question(name, question)
                    .build());
        } catch (RuntimeException e) {
            return new Outcome(name, null, "ask-agent", "decision service unavailable");
        }

        if (response.isRefused(name)) {
            String reason = response.getAnswer(name, RefusalAnswer.class).getReason();
            return new Outcome(name, null, "ask-agent", "refused: " + reason);
        }

        double probability = response.getYesNo(name).getProbability();
        String action = probability >= policy.actAt() ? policy.action()
                : probability <= policy.skipAt() ? "no-action"
                : "ask-agent";
        return new Outcome(name, round(probability), action, null);
    }

    private static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }

    record Policy(String action, double actAt, double skipAt) {}

    public record Outcome(String question, Double probability, String action, String reason) {}
}
