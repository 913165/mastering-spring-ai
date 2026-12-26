package com.floorbank.support.decision;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.decision.DecisionResponse;
import org.springframework.ai.decision.answer.YesNoAnswer;
import org.springframework.ai.decision.question.YesNoQuestion;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WhyDecisionController {

    private static final String QUESTION = "Is the customer reporting a card payment that they did not make?";

    private final ChatClient chatClient;
    private final DecisionModel decisionModel;

    public WhyDecisionController(OpenAiChatModel chatModel, DecisionModel decisionModel) {
        this.chatClient = ChatClient.create(chatModel);
        this.decisionModel = decisionModel;
    }

    @GetMapping("/decision/why/chat")
    public ChatAnswer askChat(@RequestParam String message) {
        long start = System.currentTimeMillis();
        String reply = chatClient.prompt()
                .user(QUESTION + " Answer yes or no.\n\nCustomer message: " + message)
                .call()
                .content();
        return new ChatAnswer(reply, System.currentTimeMillis() - start);
    }

    @GetMapping("/decision/why/decide")
    public Decision decide(@RequestParam String message) {
        long start = System.currentTimeMillis();
        DecisionResponse response = decisionModel.call(message, Map.of("fraud", YesNoQuestion.of(QUESTION)));
        long millis = System.currentTimeMillis() - start;

        YesNoAnswer fraud = response.getYesNo("fraud");
        return new Decision(fraud.isYes(), Math.round(fraud.getProbability() * 1000) / 1000.0, millis);
    }

    public record ChatAnswer(String reply, long millis) {
    }

    public record Decision(boolean fraud, double probability, long millis) {
    }
}
