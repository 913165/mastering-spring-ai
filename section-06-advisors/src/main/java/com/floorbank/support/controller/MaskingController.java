package com.floorbank.support.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.floorbank.support.advisor.AccountMaskingAdvisor;

@RestController
public class MaskingController {

    private final ChatClient chatClient;

    public MaskingController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultAdvisors(new AccountMaskingAdvisor())
                .build();
    }

    @GetMapping("/advisors/masked")
    public String masked(@RequestParam String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}
