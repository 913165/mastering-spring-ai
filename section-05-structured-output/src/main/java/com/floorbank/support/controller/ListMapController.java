package com.floorbank.support.controller;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ListMapController {

    private final ChatClient chatClient;

    public ListMapController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/structured/tips")
    public List<String> tips(@RequestParam String topic) {
        return chatClient.prompt()
                .user(u -> u.text("Give five short safety tips for Floor Bank customers about {topic}.")
                        .param("topic", topic))
                .call()
                .entity(new ParameterizedTypeReference<List<String>>() {});
    }

    @GetMapping("/structured/intent")
    public Map<String, Object> intent(@RequestParam String message) {
        return chatClient.prompt()
                .user(u -> u.text("Read this Floor Bank customer message. Return its intent, product, urgency and language. Message: {message}")
                        .param("message", message))
                .call()
                .entity(new ParameterizedTypeReference<Map<String, Object>>() {});
    }
}
