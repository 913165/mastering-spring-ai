package com.floorbank.support.controller;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.ChatGenerationMetadata;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FinishController {

    private final ChatClient chatClient;

    public FinishController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/finish/check")
    public Map<String, Object> check(@RequestParam String question,
                                     @RequestParam(defaultValue = "1000") int maxTokens) {
        ChatResponse response = chatClient.prompt()
                .user(question)
                .options(OpenAiChatOptions.builder()
                        .maxCompletionTokens(maxTokens))
                .call()
                .chatResponse();

        ChatGenerationMetadata metadata = response.getResult().getMetadata();

        return Map.of(
                "finishReason", metadata.getFinishReason(),
                "category", metadata.getFinishReasonCategory(),
                "answer", String.valueOf(response.getResult().getOutput().getText()));
    }
}
