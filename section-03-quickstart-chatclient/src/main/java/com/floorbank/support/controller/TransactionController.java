package com.floorbank.support.controller;

import java.util.List;

import com.floorbank.support.model.TransactionSummary;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TransactionController {

    private final ChatClient chatClient;

    public TransactionController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/transactions/summary")
    public TransactionSummary summary(@RequestParam String description) {
        return chatClient.prompt()
                .user(u -> u.text("Summarize this card transaction. Use LOW, MEDIUM or HIGH for risk: {description}")
                        .param("description", description))
                .call()
                .entity(TransactionSummary.class);
    }

    @GetMapping("/transactions/list")
    public List<TransactionSummary> list(@RequestParam String statement) {
        return chatClient.prompt()
                .user(u -> u.text("Summarize every transaction in this statement. Use LOW, MEDIUM or HIGH for risk: {statement}")
                        .param("statement", statement))
                .call()
                .entity(new ParameterizedTypeReference<List<TransactionSummary>>() {});
    }
}
