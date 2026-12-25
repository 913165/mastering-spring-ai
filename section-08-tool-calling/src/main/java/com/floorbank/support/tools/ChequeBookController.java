package com.floorbank.support.tools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChequeBookController {

    private final ChatClient chatClient;

    public ChequeBookController(ChatClient.Builder builder, ChequeBookTools chequeBookTools) {
        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .defaultTools(chequeBookTools)
                .build();
    }

    @GetMapping(value = "/tools/cheque-book", produces = MediaType.APPLICATION_JSON_VALUE)
    public String request(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    @GetMapping("/tools/cheque-book/status")
    public String status(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }
}
