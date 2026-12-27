package com.floorbank.support.security;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/secure")
public class SecureChatController {

    private final ChatClient chatClient;

    public SecureChatController(OpenAiChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    @GetMapping("/me")
    public Me me(Authentication auth) {
        return new Me(auth.getName(), auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }

    @GetMapping("/ask")
    public Reply ask(@RequestParam String question, Authentication auth) {
        String answer = chatClient.prompt()
                .system("You are the Floor Bank assistant for customers. Answer in at most two sentences.")
                .user(question).call().content();
        return new Reply(auth.getName(), answer);
    }

    @GetMapping("/staff/ask")
    public Reply staffAsk(@RequestParam String question, Authentication auth) {
        String answer = chatClient.prompt()
                .system("You are the Floor Bank assistant for bank staff. Answer in at most two sentences.")
                .user(question).call().content();
        return new Reply(auth.getName(), answer);
    }

    public record Me(String user, List<String> roles) {}

    public record Reply(String user, String answer) {}
}
