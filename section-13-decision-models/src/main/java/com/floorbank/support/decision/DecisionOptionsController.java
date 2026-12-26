package com.floorbank.support.decision;

import java.time.Duration;

import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.decision.DecisionPrompt;
import org.springframework.ai.decision.DecisionResponse;
import org.springframework.ai.decision.question.YesNoQuestion;
import org.springframework.ai.openai.OpenAiDecisionOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DecisionOptionsController {

    private static final YesNoQuestion STOP_CHEQUE = YesNoQuestion.builder()
            .text("Is the customer asking us to stop a cheque they wrote?")
            .build();

    private final DecisionModel decisionModel;

    public DecisionOptionsController(DecisionModel decisionModel) {
        this.decisionModel = decisionModel;
    }

    @GetMapping("/decision/options/default")
    public Result withDefaults(@RequestParam String message) {
        long start = System.currentTimeMillis();
        DecisionResponse response = decisionModel.call(DecisionPrompt.builder()
                .text(message)
                .question("stopCheque", STOP_CHEQUE)
                .build());
        return result(response, start);
    }

    @GetMapping("/decision/options/per-call")
    public Result perCall(@RequestParam String message, @RequestParam String customerId) {
        long start = System.currentTimeMillis();
        DecisionResponse response = decisionModel.call(DecisionPrompt.builder()
                .text(message)
                .question("stopCheque", STOP_CHEQUE)
                .options(OpenAiDecisionOptions.builder()
                        .model("gpt-6-luna")
                        .safetyIdentifier("floorbank-" + customerId)
                        .timeout(Duration.ofSeconds(5))
                        .build())
                .build());
        return result(response, start);
    }

    @GetMapping("/decision/options/timeout")
    public Attempt tightTimeout(@RequestParam String message, @RequestParam long millis) {
        long start = System.currentTimeMillis();
        try {
            DecisionResponse response = decisionModel.call(DecisionPrompt.builder()
                    .text(message)
                    .question("stopCheque", STOP_CHEQUE)
                    .options(OpenAiDecisionOptions.builder()
                            .timeout(Duration.ofMillis(millis))
                            .build())
                    .build());
            return new Attempt(true, round(response.getYesNo("stopCheque").getProbability()),
                    null, System.currentTimeMillis() - start);
        } catch (RuntimeException e) {
            return new Attempt(false, null, e.getClass().getSimpleName(), System.currentTimeMillis() - start);
        }
    }

    private Result result(DecisionResponse response, long start) {
        return new Result(decisionModel.getClass().getSimpleName(),
                response.getMetadata().getModel(),
                round(response.getYesNo("stopCheque").getProbability()),
                System.currentTimeMillis() - start);
    }

    private static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }

    public record Result(String provider, String model, double probability, long millis) {}

    public record Attempt(boolean answered, Double probability, String error, long millis) {}
}
