package com.floorbank.support.decision;

import java.util.Map;

import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.decision.answer.YesNoAnswer;
import org.springframework.ai.decision.question.YesNoQuestion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccountClosureController {

    private static final double STRICT = 0.8;

    private static final YesNoQuestion PLAIN = YesNoQuestion.of("Is the customer asking to close their account?");

    private static final YesNoQuestion DEFINED = YesNoQuestion.builder()
            .text("Is the customer asking to close their account?")
            .whenYes("The customer asks Floor Bank to close their savings or current account.")
            .whenNo("The customer only complains, compares banks, or wants to close a card, a loan or a deposit.")
            .build();

    private final DecisionModel decisionModel;

    public AccountClosureController(DecisionModel decisionModel) {
        this.decisionModel = decisionModel;
    }

    @GetMapping("/decision/closure")
    public Closure closure(@RequestParam String message) {
        YesNoAnswer plain = decisionModel.call(message, Map.of("close", PLAIN)).getYesNo("close");
        YesNoAnswer defined = decisionModel.call(message, Map.of("close", DEFINED)).getYesNo("close");
        return new Closure(result(plain), result(defined));
    }

    private Result result(YesNoAnswer answer) {
        return new Result(Math.round(answer.getProbability() * 1000) / 1000.0, answer.isYes(), answer.isYes(STRICT));
    }

    public record Result(double probability, boolean yes, boolean strictYes) {
    }

    public record Closure(Result plain, Result defined) {
    }
}
