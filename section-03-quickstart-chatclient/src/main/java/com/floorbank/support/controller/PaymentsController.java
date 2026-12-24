package com.floorbank.support.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PaymentsController {

    private final ChatClient chatClient;

    public PaymentsController(@Qualifier("paymentsChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/payments/ask")
    public String ask(@RequestParam String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}
