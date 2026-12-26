package com.floorbank.support.decision;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.decision.DecisionPrompt;
import org.springframework.ai.decision.question.YesNoQuestion;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class DecisionInputsController {

    private static final YesNoQuestion UNUSUAL = YesNoQuestion.builder()
            .text("Does this card transaction look unusual for this customer?")
            .whenYes("The city, time, amount or kind of shop does not fit how the customer normally spends.")
            .build();

    private static final YesNoQuestion CALL_BACK = YesNoQuestion.builder()
            .text("Does the customer still need someone to call them back?")
            .whenNo("The problem was solved in the chat and the customer is satisfied.")
            .build();

    private static final Map<String, List<Message>> CHATS = Map.of(
            "grace", List.of(
                    new UserMessage("Hi, my debit card was blocked after I typed the wrong PIN three times."),
                    new AssistantMessage("I've unblocked it. You can set a new PIN in the app under Cards."),
                    new UserMessage("Done, it works again. Thank you!")),
            "vikram", List.of(
                    new UserMessage("My card got stuck in your ATM at Viman Nagar."),
                    new AssistantMessage("Sorry about that. I've blocked the card and ordered a new one."),
                    new UserMessage("But I need cash today and the new card takes a week. What do I do?"),
                    new AssistantMessage("You can withdraw cash at the branch with your ID.")));

    private final DecisionModel decisionModel;

    public DecisionInputsController(DecisionModel decisionModel) {
        this.decisionModel = decisionModel;
    }

    @GetMapping("/decision/inputs/transaction")
    public Answer transaction(@RequestParam int amount, @RequestParam String merchant,
            @RequestParam String city, @RequestParam String time,
            @RequestParam String homeCity, @RequestParam int usualSpend) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("amountInRupees", amount);
        fields.put("merchant", merchant);
        fields.put("city", city);
        fields.put("localTime", time);
        fields.put("customerHomeCity", homeCity);
        fields.put("usualMonthlyCardSpendInRupees", usualSpend);

        double probability = decisionModel.call(DecisionPrompt.builder()
                .fields(fields)
                .question("unusual", UNUSUAL)
                .build()).getYesNo("unusual").getProbability();
        return new Answer("unusual", round(probability));
    }

    @GetMapping("/decision/inputs/chat")
    public Answer chat(@RequestParam String customer) {
        List<Message> messages = CHATS.get(customer);
        if (messages == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown chat");
        }
        double probability = decisionModel.call(DecisionPrompt.builder()
                .conversation(messages)
                .question("callBack", CALL_BACK)
                .build()).getYesNo("callBack").getProbability();
        return new Answer("callBack", round(probability));
    }

    private static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }

    public record Answer(String question, double probability) {
    }
}
