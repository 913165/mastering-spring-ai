package com.floorbank.support.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.floorbank.support.advisor.TraceAdvisor;
import com.floorbank.support.advisor.WordLimitAdvisor;

@RestController
public class WordLimitController {

    private final ChatClient chatClient;

    public WordLimitController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultAdvisors(new WordLimitAdvisor(40, 3), new TraceAdvisor("below", 10))
                .build();
    }

    @GetMapping("/advisors/short")
    public String answer(@RequestParam String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}
