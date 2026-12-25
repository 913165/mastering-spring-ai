package com.floorbank.support.toolsearch;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
public class ToolCostController {

    public record Cost(String answer, int toolsSent, Integer promptTokens, Integer totalTokens) {
    }

    private final ChatClient chatClient;
    private final List<ToolCallback> allTools = List.of(ToolCallbacks.from(new BankServiceTools()));

    public ToolCostController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .build();
    }

    @GetMapping("/tool-search/cost/all")
    public Cost allTools(@RequestParam String message) {
        return ask(message, allTools);
    }

    @GetMapping("/tool-search/cost/one")
    public Cost oneTool(@RequestParam String message, @RequestParam String tool) {
        List<ToolCallback> chosen = allTools.stream()
                .filter(callback -> callback.getToolDefinition().name().equals(tool))
                .toList();
        return ask(message, chosen);
    }

    private Cost ask(String message, List<ToolCallback> tools) {
        ChatResponse response = chatClient.prompt()
                .user(message)
                .toolCallbacks(tools)
                .call()
                .chatResponse();
        var usage = response.getMetadata().getUsage();
        return new Cost(response.getResult().getOutput().getText(), tools.size(),
                usage.getPromptTokens(), usage.getTotalTokens());
    }
}
