package com.floorbank.support.tools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CardController {

    private final ChatClient chatClient;
    private final CardTools cardTools;

    public CardController(ChatClient.Builder builder, CardTools cardTools) {
        this.cardTools = cardTools;
        this.chatClient = builder
                .defaultSystem("""
                        You are the support assistant of Floor Bank, a bank in India. Keep answers short.
                        When a customer asks you to block a card, block it right away.""")
                .defaultTools(cardTools)
                .build();
    }

    @GetMapping("/tools/cards")
    public String cards(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    @GetMapping("/tools/cards/list")
    public List<CardTools.Card> list(@RequestParam String customer) {
        return cardTools.listCards(customer);
    }
}
