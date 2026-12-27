package com.floorbank.support.resilience;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.GuardrailRefusal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GuardedChatController {

    // Secrets a customer should never type into a chat
    private static final List<String> SENSITIVE_WORDS = List.of("otp", "cvv", "password", "card number");

    private static final String REFUSAL = "For your safety, never share an OTP, CVV, password or card number here. "
            + "Floor Bank will never ask for them.";

    private final ChatClient chatClient;

    public GuardedChatController(ChatClient.Builder builder) {
        SafeGuardAdvisor guard = SafeGuardAdvisor.builder()
                .sensitiveWords(SENSITIVE_WORDS)
                .failureResponse(REFUSAL)
                .build();
        this.chatClient = builder
                .defaultSystem("You are the Floor Bank support assistant. Answer in at most two sentences.")
                .defaultAdvisors(guard)
                .build();
    }

    @GetMapping("/guard/chat")
    public Reply chat(@RequestParam String customer, @RequestParam String message) {
        long start = System.currentTimeMillis();
        ChatResponse response = chatClient.prompt().user(message).call().chatResponse();
        boolean blocked = GuardrailRefusal.isRefusal(response);
        return new Reply(customer, blocked, System.currentTimeMillis() - start, response.getResult().getOutput().getText());
    }

    public record Reply(String customer, boolean blocked, long elapsedMs, String answer) {
    }
}
