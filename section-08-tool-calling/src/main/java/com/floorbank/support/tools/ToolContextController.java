package com.floorbank.support.tools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ToolContextController {

    private final ChatClient chatClient;

    public ToolContextController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .defaultTools(new TransactionTools())
                .build();
    }

    @GetMapping("/tools/transactions")
    public String transactions(@RequestParam String customer, @RequestParam String message) {
        // In a real application, the customer id comes from the signed-in user
        return chatClient.prompt()
                .user(message)
                .toolContext(Map.of("customerId", customer))
                .call()
                .content();
    }
}
