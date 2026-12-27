package com.floorbank.support.observability;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ObservedChatController {

    private final ChatClient chatClient;

    // No observability code here: Spring AI records every call by itself
    public ObservedChatController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are the Floor Bank support assistant. Answer in at most two sentences.")
                .build();
    }

    @GetMapping("/observe/ask")
    public Answer ask(@RequestParam String customer, @RequestParam String question) {
        return new Answer(customer, chatClient.prompt().user(question).call().content());
    }

    public record Answer(String customer, String answer) {
    }
}
