package com.floorbank.support.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AssistantController {

    private final ChatClient chatClient;

    public AssistantController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("""
                        You are the Floor Bank support assistant.
                        Reply in {language}, in at most three sentences.
                        Never ask for or accept a PIN, OTP or password.""")
                .build();
    }

    @GetMapping("/assistant/ask")
    public String ask(@RequestParam String question,
                      @RequestParam(defaultValue = "English") String language) {
        return chatClient.prompt()
                .system(s -> s.param("language", language))
                .user(question)
                .call()
                .content();
    }
}
