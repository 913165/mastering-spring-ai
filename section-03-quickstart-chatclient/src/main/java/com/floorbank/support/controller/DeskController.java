package com.floorbank.support.controller;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DeskController {

    private final ChatClient supportClient;
    private final ChatClient fraudClient;

    public DeskController(ChatClient.Builder builder) {
        ChatClient.Builder base = builder
                .defaultSystem("You are the Floor Bank support desk. Answer in two sentences.")
                .defaultOptions(OpenAiChatOptions.builder().maxCompletionTokens(300));

        this.supportClient = base.clone().build();

        this.fraudClient = supportClient.mutate()
                .defaultSystem("You are the Floor Bank fraud desk. Answer in two sentences, "
                        + "and always tell the customer to block the card first.")
                .build();
    }

    @GetMapping("/desks/compare")
    public Map<String, String> compare(@RequestParam String question) {
        return Map.of(
                "support", supportClient.prompt().user(question).call().content(),
                "fraud", fraudClient.prompt().user(question).call().content());
    }
}
