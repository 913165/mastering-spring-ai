package com.floorbank.support.controller;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CompatController {

    private final ChatClient compatClient;

    public CompatController(@Qualifier("compatClient") ChatClient compatClient) {
        this.compatClient = compatClient;
    }

    @GetMapping("/support/compat")
    public Map<String, String> ask(@RequestParam String question) {
        ChatResponse response = compatClient.prompt().user(question).call().chatResponse();
        return Map.of(
                "model", response.getMetadata().getModel(),
                "answer", response.getResult().getOutput().getText());
    }
}
