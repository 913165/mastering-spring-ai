package com.floorbank.support.toolsearch;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.toolsearch.ToolSearchToolCallingAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.toolsearch.index.regex.RegexToolIndex;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ToolSearchController {

    public record SearchCost(String answer, Integer promptTokens, Integer totalTokens) {
    }

    private final ChatClient chatClient;

    public ToolSearchController(ChatClient.Builder builder, ToolCallingManager toolCallingManager) {
        ToolSearchToolCallingAdvisor toolSearch = ToolSearchToolCallingAdvisor.builder()
                .toolCallingManager(toolCallingManager)
                .toolIndex(new RegexToolIndex())
                .build();

        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .defaultAdvisors(toolSearch)
                .defaultToolCallbacks(ToolCallbacks.from(new BankServiceTools()))
                .build();
    }

    @GetMapping("/tool-search/ask")
    public SearchCost ask(@RequestParam String session, @RequestParam String message) {
        ChatResponse response = chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, session))
                .call()
                .chatResponse();
        var usage = response.getMetadata().getUsage();
        return new SearchCost(response.getResult().getOutput().getText(),
                usage.getPromptTokens(), usage.getTotalTokens());
    }
}
