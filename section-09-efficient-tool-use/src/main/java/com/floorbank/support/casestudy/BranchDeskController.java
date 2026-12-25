package com.floorbank.support.casestudy;

import com.floorbank.support.toolsearch.BankServiceTools;
import com.floorbank.support.toolsearch.LoggingToolIndex;
import com.floorbank.support.toolsearch.StepLogAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.toolsearch.ToolSearchToolCallingAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.toolsearch.eviction.CompositeEvictionStrategy;
import org.springframework.ai.tool.toolsearch.eviction.LruEvictionStrategy;
import org.springframework.ai.tool.toolsearch.eviction.TtlEvictionStrategy;
import org.springframework.ai.tool.toolsearch.index.lucene.LuceneToolIndex;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/case-study/branch")
public class BranchDeskController {

    public record Reply(String text, int toolsAvailable, Integer promptTokens) {
    }

    private static final String SYSTEM = """
            You are the branch service desk of Floor Bank, a bank in India.
            Help customers with accounts, cards, loans, deposits, payments and branch services.
            Keep answers short.
            """;

    private static final String SEARCH_RULES = """
            You can't see the bank's tools until you search for them with toolSearchTool.
            Use a short query in plain words, and ask for at most 3 results.
            If the customer asks for two different things, search once for each.
            """;

    private final List<ToolCallback> allTools = new ArrayList<>();
    private final ToolSearchToolCallingAdvisor toolSearch;
    private final ChatClient searchClient;
    private final ChatClient plainClient;

    public BranchDeskController(ChatClient.Builder builder, ToolCallingManager toolCallingManager) {
        allTools.addAll(List.of(ToolCallbacks.from(new BankServiceTools())));
        allTools.addAll(List.of(ToolCallbacks.from(new BranchDeskTools())));

        this.toolSearch = ToolSearchToolCallingAdvisor.builder()
                .toolCallingManager(toolCallingManager)
                .toolIndex(new LoggingToolIndex(new LuceneToolIndex(1.0f)))
                .systemMessageSuffix(SEARCH_RULES)
                .evictionStrategy(new CompositeEvictionStrategy(
                        new LruEvictionStrategy(500),
                        new TtlEvictionStrategy(Duration.ofMinutes(30))))
                .build();

        this.searchClient = builder.clone()
                .defaultSystem(SYSTEM)
                .defaultAdvisors(toolSearch, new StepLogAdvisor())
                .defaultToolCallbacks(allTools)
                .build();

        this.plainClient = builder.clone()
                .defaultSystem(SYSTEM)
                .defaultAdvisors(new StepLogAdvisor())
                .defaultToolCallbacks(allTools)
                .build();
    }

    @GetMapping("/ask")
    public Reply ask(@RequestParam String session, @RequestParam String message,
                     @RequestParam(defaultValue = "true") boolean search) {
        ChatClient chatClient = search ? searchClient : plainClient;
        ChatResponse response = chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, session))
                .call()
                .chatResponse();
        return new Reply(response.getResult().getOutput().getText(), allTools.size(),
                response.getMetadata().getUsage().getPromptTokens());
    }

    @GetMapping("/end")
    public String end(@RequestParam String session) {
        toolSearch.evictSession(session);
        return "Session " + session + " ended";
    }
}
