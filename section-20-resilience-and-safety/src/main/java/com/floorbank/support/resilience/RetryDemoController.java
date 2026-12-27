package com.floorbank.support.resilience;

import java.time.Duration;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RetryDemoController {

    private static final String FALLBACK = "Our assistant is busy right now. Please try again in a minute.";

    @GetMapping("/retry/off")
    public Attempt withoutRetry(@RequestParam String customer, @RequestParam String question) {
        return ask(customer, question, 0);
    }

    @GetMapping("/retry/on")
    public Attempt withRetry(@RequestParam String customer, @RequestParam String question) {
        return ask(customer, question, 2);
    }

    private Attempt ask(String customer, String question, int maxRetries) {
        // A timeout this short makes every call fail, so we can watch the retries
        OpenAiChatModel impatientModel = OpenAiChatModel.builder()
                .options(OpenAiChatOptions.builder()
                        .timeout(Duration.ofMillis(300))
                        .maxRetries(maxRetries)
                        .build())
                .build();

        long start = System.currentTimeMillis();
        try {
            String answer = ChatClient.create(impatientModel).prompt().user(question).call().content();
            return new Attempt(customer, maxRetries, System.currentTimeMillis() - start, answer, null);
        }
        catch (RuntimeException ex) {
            // The library gave up: answer with a friendly fallback instead of an error page
            return new Attempt(customer, maxRetries, System.currentTimeMillis() - start, FALLBACK,
                    ex.getClass().getSimpleName());
        }
    }

    public record Attempt(String customer, int maxRetries, long elapsedMs, String answer, String error) {
    }
}
