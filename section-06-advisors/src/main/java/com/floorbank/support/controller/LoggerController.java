package com.floorbank.support.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.floorbank.support.model.CardDispute;

@RestController
public class LoggerController {

    private final ChatClient chatClient;

    public LoggerController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/advisors/logged")
    public String logged(@RequestParam String question) {
        return chatClient.prompt()
                .advisors(new SimpleLoggerAdvisor())
                .user(question)
                .call()
                .content();
    }

    @GetMapping("/advisors/logged/dispute")
    public CardDispute dispute(@RequestParam String message) {
        return chatClient.prompt()
                .advisors(new SimpleLoggerAdvisor())
                .user(u -> u.text("Read this card dispute: {message}").param("message", message))
                .call()
                .entity(CardDispute.class);
    }
}
