package com.floorbank.support.controller;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PatternsController {

    private final ChatClient chatClient;

    public PatternsController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/patterns/label")
    public Map<String, Object> label(@RequestParam String entry) {
        String zeroShot = chatClient.prompt()
                .user("Which spending category is this bank statement entry? " + entry)
                .call()
                .content();

        String fewShot = chatClient.prompt()
                .system("You label bank statement entries for Floor Bank, a bank in India. "
                        + "Reply with one lowercase word.")
                .messages(
                        new UserMessage("UPI-ZOMATO-ORDER 8812"), new AssistantMessage("food"),
                        new UserMessage("NEFT-RENT-DEC-LANDLORD"), new AssistantMessage("housing"),
                        new UserMessage("ATM WDL MG ROAD"), new AssistantMessage("cash"))
                .user(entry)
                .call()
                .content();

        return Map.of("entry", entry, "zeroShot", zeroShot, "fewShot", fewShot);
    }
}
