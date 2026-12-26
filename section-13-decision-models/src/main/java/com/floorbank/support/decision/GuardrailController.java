package com.floorbank.support.decision;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.decision.DecisionPrompt;
import org.springframework.ai.decision.DecisionResponse;
import org.springframework.ai.decision.question.YesNoQuestion;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GuardrailController {

    private static final YesNoQuestion INVESTMENT_ADVICE = YesNoQuestion.builder()
            .text("Is the customer asking us to recommend what to invest in, such as which shares, funds or coins to buy or sell?")
            .whenNo("The customer asks for facts about bank products, such as deposit rates or how a product works.")
            .build();

    private static final YesNoQuestion OTHER_ACCOUNT = YesNoQuestion.builder()
            .text("Is the customer asking for details of an account that belongs to someone else?")
            .build();

    private static final double BLOCK_AT = 0.5;

    private static final Map<String, String> BLOCKED_REPLIES = Map.of(
            "investmentAdvice", "We can't recommend investments. Our certified advisors can help: book a free session in the app under Wealth.",
            "otherAccount", "For privacy, we can only discuss accounts in your own name.",
            "checkFailed", "Sorry, I can't answer that right now. Please try again, or use Help in the app.");

    private static final String SYSTEM = """
            You are the support assistant of Floor Bank, an Indian bank.
            Answer in at most two sentences. If you don't know a current rate, say the customer can see it in the app.
            """;

    private final ChatClient chatClient;
    private final DecisionModel decisionModel;

    public GuardrailController(OpenAiChatModel chatModel, DecisionModel decisionModel) {
        this.chatClient = ChatClient.create(chatModel);
        this.decisionModel = decisionModel;
    }

    @GetMapping("/decision/guard/ask")
    public Reply ask(@RequestParam String message) {
        long start = System.currentTimeMillis();
        DecisionResponse check;
        try {
            check = decisionModel.call(DecisionPrompt.builder()
                    .text(message)
                    .question("investmentAdvice", INVESTMENT_ADVICE)
                    .question("otherAccount", OTHER_ACCOUNT)
                    .build());
        } catch (RuntimeException e) {
            return blocked("checkFailed", null, start, start);
        }
        long checked = System.currentTimeMillis();

        for (String rule : List.of("investmentAdvice", "otherAccount")) {
            if (check.isRefused(rule)) {
                return blocked(rule, null, start, checked);
            }
            double probability = check.getYesNo(rule).getProbability();
            if (probability >= BLOCK_AT) {
                return blocked(rule, round(probability), start, checked);
            }
        }

        String reply = chatClient.prompt()
                .system(SYSTEM)
                .user(message)
                .call()
                .content();
        return new Reply(false, null, null, reply, checked - start, System.currentTimeMillis() - start);
    }

    private Reply blocked(String rule, Double probability, long start, long checked) {
        return new Reply(true, rule, probability, BLOCKED_REPLIES.get(rule),
                checked - start, System.currentTimeMillis() - start);
    }

    private static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }

    public record Reply(boolean blocked, String rule, Double probability, String reply,
            long checkMillis, long totalMillis) {}
}
