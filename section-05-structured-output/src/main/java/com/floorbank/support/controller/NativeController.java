package com.floorbank.support.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.floorbank.support.model.CardDispute;
import com.floorbank.support.model.PaymentBatch;

@RestController
public class NativeController {

    private final ChatClient chatClient;

    public NativeController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/structured/native/dispute")
    public CardDispute dispute(@RequestParam String message) {
        return chatClient.prompt()
                .user(u -> u.text("Read this Floor Bank card dispute and fill in the details. Message: {message}")
                        .param("message", message))
                .call()
                .entity(CardDispute.class, spec -> spec.useProviderStructuredOutput());
    }

    @GetMapping("/structured/native/payments")
    public PaymentBatch payments(@RequestParam String message) {
        return chatClient.prompt()
                .user(u -> u.text("List every payment in this Floor Bank customer message. Message: {message}")
                        .param("message", message))
                .call()
                .entity(PaymentBatch.class, spec -> spec.useProviderStructuredOutput());
    }
}
