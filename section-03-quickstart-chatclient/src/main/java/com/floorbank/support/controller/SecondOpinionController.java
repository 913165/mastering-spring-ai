package com.floorbank.support.controller;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SecondOpinionController {

    private final ChatClient draftClient;
    private final ChatClient reviewClient;

    public SecondOpinionController(ChatClient.Builder builder,
                                   @Qualifier("reviewClient") ChatClient reviewClient) {
        this.draftClient = builder
                .defaultSystem("You are the Floor Bank support assistant. Reply to the customer in two sentences.")
                .build();
        this.reviewClient = reviewClient;
    }

    @GetMapping("/support/second-opinion")
    public Map<String, String> secondOpinion(@RequestParam String message) {
        ChatResponse draft = draftClient.prompt().user(message).call().chatResponse();
        String reply = draft.getResult().getOutput().getText();
        ChatResponse review = reviewClient.prompt()
                .user("Customer: " + message + "\nReply: " + reply)
                .call()
                .chatResponse();
        return Map.of(
                "draft", reply,
                "draftModel", draft.getMetadata().getModel(),
                "review", review.getResult().getOutput().getText(),
                "reviewModel", review.getMetadata().getModel());
    }
}
