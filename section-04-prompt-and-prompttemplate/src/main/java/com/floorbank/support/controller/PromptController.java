package com.floorbank.support.controller;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PromptController {

    private final ChatClient chatClient;

    public PromptController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/prompt/history")
    public Map<String, Object> history(@RequestParam String question) {
        Prompt prompt = new Prompt(List.of(
                new SystemMessage("You are the Floor Bank support assistant. Answer in two sentences."),
                new UserMessage("I want to send 60,000 rupees to my brother tonight."),
                new AssistantMessage("For tonight, an instant transfer is best, because it works around the clock."),
                new UserMessage(question)));

        String answer = chatClient.prompt(prompt).call().content();

        return Map.of(
                "messages", prompt.getInstructions().stream().map(m -> m.getMessageType().name()).toList(),
                "answer", answer);
    }
}
