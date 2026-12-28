package com.floorbank.local;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OllamaOptionsController {

    private final ChatClient chatClient;

    public OllamaOptionsController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are the Floor Bank support assistant in India. Amounts are in rupees.")
                .build();
    }

    @GetMapping("/local/options")
    public Comparison compare(@RequestParam String customer, @RequestParam String question) {
        // The model's own defaults
        Run standard = run(question, OllamaChatOptions.builder());

        // Tuned for short, steady answers
        Run tuned = run(question, OllamaChatOptions.builder()
                .temperature(0.0)     // no randomness
                .numPredict(60)       // stop after 60 tokens
                .numCtx(2048)         // a smaller context window uses less memory
                .keepAlive("30m"));   // keep the model loaded for 30 minutes

        return new Comparison(customer, question, standard, tuned);
    }

    private Run run(String question, OllamaChatOptions.Builder options) {
        long start = System.currentTimeMillis();
        ChatResponse response = chatClient.prompt().user(question).options(options).call().chatResponse();
        return new Run(System.currentTimeMillis() - start,
                response.getMetadata().getUsage().getCompletionTokens(),
                response.getResult().getOutput().getText());
    }

    public record Run(long elapsedMs, Integer outputTokens, String answer) {
    }

    public record Comparison(String customer, String question, Run standard, Run tuned) {
    }
}
