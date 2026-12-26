package com.floorbank.support.disputes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.decision.DecisionPrompt;
import org.springframework.ai.decision.DecisionResponse;
import org.springframework.ai.decision.answer.ChoiceAnswer;
import org.springframework.ai.decision.question.ChoiceQuestion;
import org.springframework.ai.decision.question.ScoreQuestion;
import org.springframework.ai.decision.question.YesNoQuestion;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CardDisputeRouterController {

    private static final YesNoQuestion FRAUD = YesNoQuestion.builder()
            .text("Does the customer say they did not make or allow this card payment?")
            .whenNo("The customer made the payment, but has a problem with it.")
            .build();

    private static final ChoiceQuestion KIND = ChoiceQuestion.builder()
            .text("What kind of card dispute is this?")
            .option("unauthorised", "Someone else used the card or card details")
            .option("duplicate", "The same payment was taken more than once")
            .option("not-received", "The goods or service never arrived")
            .option("wrong-amount", "The amount charged differs from the agreed price")
            .option("refund-missing", "The shop promised a refund that has not arrived")
            .build();

    private static final ScoreQuestion URGENCY = ScoreQuestion.builder()
            .text("How urgent is this dispute for the bank?")
            .level("low", "Small amount, nothing more can go wrong")
            .level("medium", "A real loss, but it can wait a day")
            .level("high", "A large loss, or the card may be used again")
            .build();

    private static final Map<String, String> QUEUES = Map.of(
            "duplicate", "refunds-team",
            "not-received", "chargeback-team",
            "wrong-amount", "chargeback-team",
            "refund-missing", "merchant-follow-up");

    private final DecisionModel decisionModel;

    public CardDisputeRouterController(DecisionModel decisionModel) {
        this.decisionModel = decisionModel;
    }

    @GetMapping("/disputes/route")
    public Route route(@RequestParam String message, @RequestParam int amount, @RequestParam String merchant) {
        long start = System.currentTimeMillis();
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("customerMessage", message);
        fields.put("amountInRupees", amount);
        fields.put("merchant", merchant);

        DecisionResponse response;
        try {
            response = decisionModel.call(DecisionPrompt.builder()
                    .fields(fields)
                    .question("fraud", FRAUD)
                    .question("kind", KIND)
                    .question("urgency", URGENCY)
                    .build());
        } catch (RuntimeException e) {
            return toPerson("decision service unavailable", start);
        }
        for (String name : List.of("fraud", "kind", "urgency")) {
            if (response.isRefused(name)) {
                return toPerson("the model refused: " + name, start);
            }
        }

        double fraud = response.getYesNo("fraud").getProbability();
        ChoiceAnswer kind = response.getChoice("kind");
        double kindProbability = kind.getProbability(kind.getValue());
        String urgency = URGENCY.getLevelLabels().get(response.getScore("urgency").getNearestLevel());

        String queue;
        String reason;
        if (fraud >= 0.9 && kind.getValue().equals("unauthorised") && kindProbability >= 0.8) {
            queue = "fraud-team";
            reason = "block the card and raise a chargeback";
        } else if (fraud <= 0.1 && !kind.getValue().equals("unauthorised") && kindProbability >= 0.8) {
            queue = QUEUES.get(kind.getValue());
            reason = "clear " + kind.getValue() + " dispute";
        } else {
            queue = "dispute-desk";
            reason = "not sure, a person checks";
        }
        return new Route(queue, urgency, reason, round(fraud), kind.getValue(), round(kindProbability),
                System.currentTimeMillis() - start);
    }

    private Route toPerson(String reason, long start) {
        return new Route("dispute-desk", "medium", reason, null, null, null, System.currentTimeMillis() - start);
    }

    private static Double round(double value) {
        return Math.round(value * 100) / 100.0;
    }

    public record Route(String queue, String priority, String reason, Double fraud, String kind,
            Double kindProbability, long millis) {}
}
