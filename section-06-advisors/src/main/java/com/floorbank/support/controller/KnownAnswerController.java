package com.floorbank.support.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.floorbank.support.advisor.KnownAnswerAdvisor;

@RestController
public class KnownAnswerController {

    private final ChatClient chatClient;

    public KnownAnswerController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultAdvisors(new KnownAnswerAdvisor(), new SimpleLoggerAdvisor(1))
                .build();
    }

    @GetMapping("/advisors/known")
    public String answer(@RequestParam String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}
