package com.floorbank.support.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class StreamController {

    private final ChatClient chatClient;

    public StreamController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping(value = "/support/stream", produces = "text/plain;charset=UTF-8")
    public Flux<String> stream(@RequestParam String question) {
        return chatClient.prompt()
                .system("You are a Floor Bank support assistant. Answer in short numbered steps, in plain text.")
                .user(question)
                .stream()
                .content();
    }
}
