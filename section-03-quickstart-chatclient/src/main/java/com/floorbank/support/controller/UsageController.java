package com.floorbank.support.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.metadata.RateLimit;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UsageController {

    private final ChatClient chatClient;

    public UsageController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are the Floor Bank support assistant. Answer in two sentences.")
                .build();
    }

    @GetMapping("/support/usage")
    public Map<String, Object> usage(@RequestParam String question) {
        ChatResponse response = chatClient.prompt().user(question).call().chatResponse();
        ChatResponseMetadata metadata = response.getMetadata();
        Usage usage = metadata.getUsage();
        RateLimit rateLimit = metadata.getRateLimit();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", metadata.getId());
        result.put("model", metadata.getModel());
        result.put("promptTokens", usage.getPromptTokens());
        result.put("completionTokens", usage.getCompletionTokens());
        result.put("totalTokens", usage.getTotalTokens());
        result.put("requestsRemaining", rateLimit.getRequestsRemaining());
        result.put("tokensRemaining", rateLimit.getTokensRemaining());
        result.put("answer", response.getResult().getOutput().getText());
        return result;
    }
}
