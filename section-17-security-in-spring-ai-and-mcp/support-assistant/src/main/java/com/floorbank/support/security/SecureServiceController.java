package com.floorbank.support.security;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SecureServiceController {

    private final ChatClient chatClient;
    private final StaffTools staffTools;

    public SecureServiceController(OpenAiChatModel chatModel, StaffTools staffTools) {
        this.chatClient = ChatClient.create(chatModel);
        this.staffTools = staffTools;
    }

    @GetMapping("/secure/service/ask")
    public Reply ask(@RequestParam String question, Authentication auth) {
        String answer = chatClient.prompt()
                .system("You are the Floor Bank service assistant. Use the tools. If a tool fails, say so plainly.")
                .user(question)
                .tools(staffTools)
                .call().content();
        return new Reply(auth.getName(), answer);
    }

    public record Reply(String user, String answer) {}
}
