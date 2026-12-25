package com.floorbank.support.toolsearch;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.toolsearch.ToolSearchToolCallingAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.toolsearch.index.decision.DecisionToolIndex;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DecisionSearchController {

    private final ChatClient chatClient;

    public DecisionSearchController(ChatClient.Builder builder, ToolCallingManager toolCallingManager,
                                    DecisionModel decisionModel) {
        DecisionToolIndex decisionIndex = DecisionToolIndex.builder(decisionModel)
                .applicabilityThreshold(0.5)
                .build();

        ToolSearchToolCallingAdvisor toolSearch = ToolSearchToolCallingAdvisor.builder()
                .toolCallingManager(toolCallingManager)
                .toolIndex(new LoggingToolIndex(decisionIndex))
                .build();

        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .defaultAdvisors(toolSearch, new StepLogAdvisor())
                .defaultToolCallbacks(ToolCallbacks.from(new BankServiceTools()))
                .build();
    }

    @GetMapping("/tool-search/decision")
    public String ask(@RequestParam String session, @RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, session))
                .call()
                .content();
    }
}
