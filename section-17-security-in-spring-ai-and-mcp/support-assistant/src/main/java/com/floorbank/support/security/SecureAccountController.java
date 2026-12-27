package com.floorbank.support.security;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SecureAccountController {

    private final ChatClient chatClient;
    private final AccountTools accountTools;

    public SecureAccountController(OpenAiChatModel chatModel, AccountTools accountTools) {
        this.chatClient = ChatClient.create(chatModel);
        this.accountTools = accountTools;
    }

    @GetMapping("/secure/accounts/ask")
    public Reply ask(@RequestParam String question, Authentication auth) {
        String answer = chatClient.prompt()
                .system("You are the Floor Bank assistant. Use the tools to look up accounts. Amounts are in rupees.")
                .user(question)
                .tools(accountTools)
                .toolContext(Map.of("user", auth.getName()))
                .call().content();
        return new Reply(auth.getName(), answer);
    }

    public record Reply(String user, String answer) {}
}
