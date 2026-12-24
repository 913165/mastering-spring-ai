package com.floorbank.support.controller;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ExplainController {

    private final ChatClient chatClient;

    public ExplainController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/explain/quick")
    public String quick(@RequestParam String question) {
        return chatClient.prompt(question)
                .call()
                .content();
    }

    @GetMapping("/explain/agent")
    public String agent(@RequestParam String question) {
        return chatClient.prompt()
                .system("You are a Floor Bank support agent. Answer in three short bullet points.")
                .user(question)
                .call()
                .content();
    }

    @GetMapping("/explain/prompt")
    public String fromPrompt(@RequestParam String question) {
        Prompt prompt = new Prompt(List.of(
                new SystemMessage("You are a Floor Bank support agent. Answer in three short bullet points."),
                new UserMessage(question)));
        return chatClient.prompt(prompt)
                .call()
                .content();
    }
}
