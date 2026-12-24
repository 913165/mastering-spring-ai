package com.floorbank.support.controller;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ResponseController {

    private final ChatClient chatClient;

    public ResponseController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/responses/text")
    public String text(@RequestParam String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }

    @GetMapping("/responses/details")
    public Map<String, Object> details(@RequestParam String question) {
        ChatResponse response = chatClient.prompt()
                .user(question)
                .call()
                .chatResponse();

        return Map.of(
                "answer", response.getResult().getOutput().getText(),
                "model", response.getMetadata().getModel(),
                "generations", response.getResults().size(),
                "totalTokens", response.getMetadata().getUsage().getTotalTokens());
    }
}
