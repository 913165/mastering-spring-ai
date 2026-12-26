package com.floorbank.support.decision;

import java.util.Map;

import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.decision.DecisionPrompt;
import org.springframework.ai.decision.DecisionResponse;
import org.springframework.ai.decision.question.ChoiceQuestion;
import org.springframework.ai.decision.question.DecisionQuestion;
import org.springframework.ai.decision.question.ScoreQuestion;
import org.springframework.ai.decision.question.YesNoQuestion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MessageReviewController {

    private static final YesNoQuestion FRAUD = YesNoQuestion.builder()
            .text("Is the customer reporting a payment that they did not make?")
            .whenNo("The customer made the payment, or asks about something else.")
            .build();

    private static final ChoiceQuestion TOPIC = ChoiceQuestion.builder()
            .text("Which product is the message about?")
            .option("card", "A debit or credit card, or charges on the card")
            .option("loan", "A loan or an EMI")
            .option("deposit", "A fixed or recurring deposit")
            .option("payment", "UPI, NEFT, RTGS or a bill payment")
            .option("other", "Anything else")
            .build();

    private static final ScoreQuestion URGENCY = ScoreQuestion.of("How urgent is the problem?",
            "low", "medium", "high", "critical");

    private final DecisionModel decisionModel;

    public MessageReviewController(DecisionModel decisionModel) {
        this.decisionModel = decisionModel;
    }

    @GetMapping("/decision/review/one-call")
    public Review oneCall(@RequestParam String message) {
        long start = System.currentTimeMillis();
        DecisionResponse response = decisionModel.call(DecisionPrompt.builder()
                .text(message)
                .question("fraud", FRAUD)
                .question("topic", TOPIC)
                .question("urgency", URGENCY)
                .build());
        long millis = System.currentTimeMillis() - start;

        return review(response, response, response, 1, millis, tokens(response));
    }

    @GetMapping("/decision/review/three-calls")
    public Review threeCalls(@RequestParam String message) {
        long start = System.currentTimeMillis();
        DecisionResponse fraud = ask(message, "fraud", FRAUD);
        DecisionResponse topic = ask(message, "topic", TOPIC);
        DecisionResponse urgency = ask(message, "urgency", URGENCY);
        long millis = System.currentTimeMillis() - start;

        return review(fraud, topic, urgency, 3, millis, tokens(fraud) + tokens(topic) + tokens(urgency));
    }

    private DecisionResponse ask(String message, String name, DecisionQuestion question) {
        return decisionModel.call(message, Map.of(name, question));
    }

    private Review review(DecisionResponse fraud, DecisionResponse topic, DecisionResponse urgency,
            int calls, long millis, int tokens) {
        return new Review(
                Math.round(fraud.getYesNo("fraud").getProbability() * 100) / 100.0,
                topic.getChoice("topic").getValue(),
                URGENCY.getLevelLabels().get(urgency.getScore("urgency").getNearestLevel()),
                calls, millis, tokens);
    }

    private static int tokens(DecisionResponse response) {
        return response.getMetadata().getUsage().getTotalTokens();
    }

    public record Review(double fraud, String topic, String urgency, int calls, long millis, int tokens) {
    }
}
