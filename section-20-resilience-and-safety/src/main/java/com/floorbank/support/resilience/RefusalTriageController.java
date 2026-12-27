package com.floorbank.support.resilience;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.GuardrailRefusalException;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RefusalTriageController {

    public enum Topic { CARD, PAYMENTS, ACCOUNT, SECURITY }

    public record Triage(Topic topic, boolean urgent, String summary) {
    }

    private final ChatClient chatClient;

    public RefusalTriageController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("Triage a Floor Bank customer message. Write the summary in one short sentence.")
                .defaultAdvisors(SafeGuardAdvisor.builder()
                        .sensitiveWords(List.of("otp", "cvv", "password", "card number"))
                        .failureResponse("Please don't share secret card or login details in chat.")
                        .build())
                .build();
    }

    @GetMapping("/guard/triage")
    public Result triage(@RequestParam String customer, @RequestParam String message) {
        try {
            Triage triage = chatClient.prompt().user(message).call().entity(Triage.class);
            return new Result(customer, false, triage, null);
        }
        catch (GuardrailRefusalException ex) {
            // No structured answer to convert: build a safe one in code, and keep the refusal text
            Triage safe = new Triage(Topic.SECURITY, true, "Customer shared sensitive details");
            return new Result(customer, true, safe, ex.getRefusal());
        }
    }

    public record Result(String customer, boolean refused, Triage triage, String refusal) {
    }
}
