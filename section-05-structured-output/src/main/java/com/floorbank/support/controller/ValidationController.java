package com.floorbank.support.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.floorbank.support.model.CardDispute;

import tools.jackson.core.JacksonException;

@RestController
public class ValidationController {

    private static final String RULES = "You are the support assistant of Floor Bank, a bank in India. "
            + "Never guess. If a detail is not in the message, leave that field out.";

    private final ChatClient chatClient;

    public ValidationController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/structured/check/plain")
    public CardDispute plain(@RequestParam String message) {
        return chatClient.prompt()
                .system(RULES)
                .user(u -> u.text("Read this card dispute and fill in the details. Message: {message}")
                        .param("message", message))
                .call()
                .entity(CardDispute.class);
    }

    @GetMapping("/structured/check/validated")
    public Map<String, Object> validated(@RequestParam String message) {
        Map<String, Object> out = new LinkedHashMap<>();
        try {
            ResponseEntity<ChatResponse, CardDispute> result = chatClient.prompt()
                    .system(RULES)
                    .user(u -> u.text("Read this card dispute and fill in the details. Message: {message}")
                            .param("message", message))
                    .call()
                    .responseEntity(CardDispute.class, spec -> spec.validateSchema());
            out.put("dispute", result.entity());
            out.put("totalTokens", result.response().getMetadata().getUsage().getTotalTokens());
        } catch (JacksonException e) {
            out.put("error", "Some details are missing. Please ask the customer for them.");
        }
        return out;
    }
}
