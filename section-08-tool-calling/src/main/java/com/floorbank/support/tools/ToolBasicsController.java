package com.floorbank.support.tools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ToolBasicsController {

    private final ChatClient chatClient;

    public ToolBasicsController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .build();
    }

    @GetMapping("/tools/without")
    public String withoutTools(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    @GetMapping("/tools/balance")
    public String balance(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .tools(new AccountTools())
                .call()
                .content();
    }
}
