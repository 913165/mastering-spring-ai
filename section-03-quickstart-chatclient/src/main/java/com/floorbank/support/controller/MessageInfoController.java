package com.floorbank.support.controller;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MessageInfoController {

    private final ChatClient chatClient;

    public MessageInfoController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are the Floor Bank support assistant. Answer in one sentence.")
                .build();
    }

    @GetMapping("/messages/info")
    public Map<String, Object> info(@RequestParam String question) {
        AssistantMessage message = chatClient.prompt()
                .user(question)
                .call()
                .chatResponse()
                .getResult()
                .getOutput();

        return Map.of(
                "messageType", message.getMessageType(),
                "metadata", message.getMetadata(),
                "text", message.getText());
    }
}
