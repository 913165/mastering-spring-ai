package com.floorbank.local;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LocalChatController {

    private final ChatClient chatClient;

    // The same ChatClient code as with OpenAI: the Ollama starter supplies the model
    public LocalChatController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are the Floor Bank support assistant in India. Amounts are in rupees. "
                        + "Answer in at most two sentences.")
                .build();
    }

    @GetMapping("/local/ask")
    public Answer ask(@RequestParam String customer, @RequestParam String question) {
        long start = System.currentTimeMillis();
        String answer = chatClient.prompt().user(question).call().content();
        return new Answer(customer, "llama3.2:3b", System.currentTimeMillis() - start, answer);
    }

    public record Answer(String customer, String model, long elapsedMs, String answer) {
    }
}
