package com.floorbank.support.controller;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RoutingController {

    private final ChatClient triageClient;
    private final ChatClient expertClient;

    public RoutingController(@Qualifier("triageClient") ChatClient triageClient,
                             @Qualifier("expertClient") ChatClient expertClient) {
        this.triageClient = triageClient;
        this.expertClient = expertClient;
    }

    @GetMapping("/support/route")
    public Map<String, String> route(@RequestParam String message) {
        ChatResponse triage = triageClient.prompt().user(message).call().chatResponse();
        ChatResponse expert = expertClient.prompt().user(message).call().chatResponse();
        return Map.of(
                "category", triage.getResult().getOutput().getText(),
                "triageModel", triage.getMetadata().getModel(),
                "answer", expert.getResult().getOutput().getText(),
                "expertModel", expert.getMetadata().getModel());
    }
}
