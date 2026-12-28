package com.floorbank.local;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LocalToolsController {

    public enum Category { CARD, PAYMENT, ACCOUNT, OTHER }

    public record Complaint(Category category, boolean urgent, String summary) {
    }

    private final ChatClient chatClient;

    public LocalToolsController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are the Floor Bank support assistant. Answer in one or two sentences.")
                .build();
    }

    @GetMapping("/local/card")
    public Reply card(@RequestParam String customer, @RequestParam String question) {
        String answer = chatClient.prompt()
                .user("Customer " + customer + " asks: " + question)
                .tools(new CardTools())
                .call()
                .content();
        return new Reply(customer, answer);
    }

    @GetMapping("/local/triage")
    public Triaged triage(@RequestParam String customer, @RequestParam String complaint) {
        Complaint result = chatClient.prompt()
                .system("""
                        Classify a Floor Bank complaint.
                        CARD: card blocked, lost or not working.
                        PAYMENT: money moved, withdrawn or debited, including fraud.
                        ACCOUNT: profile, address, statements or KYC.
                        OTHER: anything else.
                        urgent is true only if money has already been lost or the customer cannot use their card now.""")
                .user(complaint)
                .options(OllamaChatOptions.builder().temperature(0.0))
                .call()
                // Ollama enforces the record's JSON schema, instead of trusting the prompt
                .entity(Complaint.class, spec -> spec.useProviderStructuredOutput());
        return new Triaged(customer, result);
    }

    public record Reply(String customer, String answer) {
    }

    public record Triaged(String customer, Complaint complaint) {
    }
}
