package com.floorbank.support.toolsearch;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.toolsearch.ToolSearchToolCallingAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.toolsearch.eviction.CompositeEvictionStrategy;
import org.springframework.ai.tool.toolsearch.eviction.LruEvictionStrategy;
import org.springframework.ai.tool.toolsearch.eviction.TtlEvictionStrategy;
import org.springframework.ai.tool.toolsearch.index.regex.RegexToolIndex;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
public class SessionsController {

    private final ToolSearchToolCallingAdvisor toolSearch;
    private final ChatClient chatClient;

    public SessionsController(ChatClient.Builder builder, ToolCallingManager toolCallingManager) {
        var eviction = new CompositeEvictionStrategy(
                new LruEvictionStrategy(2),
                new TtlEvictionStrategy(Duration.ofMinutes(30)));

        this.toolSearch = ToolSearchToolCallingAdvisor.builder()
                .toolCallingManager(toolCallingManager)
                .toolIndex(new RegexToolIndex())
                .evictionStrategy(new LoggingEvictionStrategy(eviction))
                .build();

        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .defaultAdvisors(toolSearch)
                .defaultToolCallbacks(ToolCallbacks.from(new BankServiceTools()))
                .build();
    }

    @GetMapping("/tool-search/sessions/ask")
    public String ask(@RequestParam String session, @RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, session))
                .call()
                .content();
    }

    @GetMapping("/tool-search/sessions/end")
    public String end(@RequestParam String session) {
        toolSearch.evictSession(session);
        return "Session " + session + " ended";
    }
}
