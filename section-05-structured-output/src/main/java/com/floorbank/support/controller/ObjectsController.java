package com.floorbank.support.controller;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.floorbank.support.model.CardDispute;
import com.floorbank.support.model.TransferRequest;

@RestController
public class ObjectsController {

    private final ChatClient chatClient;

    public ObjectsController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/structured/dispute")
    public CardDispute dispute(@RequestParam String message) {
        return chatClient.prompt()
                .user(u -> u.text("Read this Floor Bank card dispute and fill in the details. Message: {message}")
                        .param("message", message))
                .call()
                .entity(CardDispute.class);
    }

    @GetMapping("/structured/payments")
    public List<TransferRequest> payments(@RequestParam String message) {
        return chatClient.prompt()
                .user(u -> u.text("List every payment in this Floor Bank customer message. Message: {message}")
                        .param("message", message))
                .call()
                .entity(new ParameterizedTypeReference<List<TransferRequest>>() {});
    }
}
