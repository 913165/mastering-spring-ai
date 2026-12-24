package com.floorbank.support.controller;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CardHelpController {

    private final ChatClient chatClient;

    public CardHelpController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are the Floor Bank card support assistant. Answer in one short paragraph.")
                .defaultOptions(OpenAiChatOptions.builder().maxCompletionTokens(400))
                .build();
    }

    @GetMapping("/cards/help")
    public Map<String, Object> help(@RequestParam String question,
                                    @RequestParam(defaultValue = "false") boolean brief) {
        var request = chatClient.prompt().user(question);
        if (brief) {
            request = request.options(OpenAiChatOptions.builder().maxCompletionTokens(40));
        }
        ChatResponse response = request.call().chatResponse();
        return Map.of(
                "finishReason", response.getResult().getMetadata().getFinishReason(),
                "completionTokens", response.getMetadata().getUsage().getCompletionTokens(),
                "answer", response.getResult().getOutput().getText());
    }
}
