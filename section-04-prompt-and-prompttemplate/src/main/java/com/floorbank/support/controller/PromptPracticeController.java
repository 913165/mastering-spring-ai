package com.floorbank.support.controller;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PromptPracticeController {

    private final ChatClient chatClient;

    public PromptPracticeController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/prompt/practice")
    public Map<String, Object> practice(@RequestParam String question,
                                        @RequestParam(defaultValue = "English") String language) {
        Prompt base = new Prompt(
                List.of(new SystemMessage("You are the Floor Bank support assistant. Answer in two sentences."),
                        new UserMessage(question)),
                OpenAiChatOptions.builder().model("gpt-5.4-mini").maxCompletionTokens(200).build());

        Prompt localized = base.augmentSystemMessage(
                base.getSystemMessage().getText() + " Reply in " + language + ".");

        ChatResponse response = chatClient.prompt(localized).call().chatResponse();

        return Map.of(
                "system", localized.getSystemMessage().getText(),
                "model", response.getMetadata().getModel(),
                "completionTokens", response.getMetadata().getUsage().getCompletionTokens(),
                "answer", response.getResult().getOutput().getText());
    }
}
