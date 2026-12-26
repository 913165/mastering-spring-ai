package com.floorbank.support.decision;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.decision.answer.ChoiceAnswer;
import org.springframework.ai.decision.question.ChoiceQuestion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TopicRouterController {

    private static final ChoiceQuestion PLAIN = ChoiceQuestion.of("Which product is the message about?",
            "card", "loan", "deposit", "payment", "other");

    private static final ChoiceQuestion DESCRIBED = ChoiceQuestion.builder()
            .text("Which product is the message about?")
            .option("card", "A debit or credit card: lost, blocked, declined, or charges on the card")
            .option("loan", "A home, car or personal loan, including EMIs taken from the account")
            .option("deposit", "A fixed or recurring deposit: opening, interest, maturity, closing early")
            .option("payment", "Sending money: UPI, NEFT, RTGS or a bill payment that failed or is late")
            .option("other", "Anything else")
            .build();

    private final DecisionModel decisionModel;

    public TopicRouterController(DecisionModel decisionModel) {
        this.decisionModel = decisionModel;
    }

    @GetMapping("/decision/topic")
    public Topic topic(@RequestParam String message) {
        ChoiceAnswer plain = decisionModel.call(message, Map.of("topic", PLAIN)).getChoice("topic");
        ChoiceAnswer described = decisionModel.call(message, Map.of("topic", DESCRIBED)).getChoice("topic");
        return new Topic(result(plain), result(described));
    }

    private Result result(ChoiceAnswer answer) {
        Map<String, Double> ranked = new LinkedHashMap<>();
        answer.getRankedOptions().stream().limit(3)
                .forEach(option -> ranked.put(option, round(answer.getProbability(option))));
        return new Result(answer.getValue(), round(answer.getProbability()), ranked);
    }

    private static double round(Double value) {
        return value == null ? 0 : Math.round(value * 1000) / 1000.0;
    }

    public record Result(String value, double probability, Map<String, Double> top3) {
    }

    public record Topic(Result plain, Result described) {
    }
}
