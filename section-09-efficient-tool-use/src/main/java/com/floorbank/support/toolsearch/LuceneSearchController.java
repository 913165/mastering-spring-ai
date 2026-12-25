package com.floorbank.support.toolsearch;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.toolsearch.ToolSearchToolCallingAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.toolsearch.ToolIndex;
import org.springframework.ai.tool.toolsearch.index.lucene.LuceneToolIndex;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LuceneSearchController {

    private final ChatClient defaultClient;
    private final ChatClient strictClient;

    public LuceneSearchController(ChatClient.Builder builder, ToolCallingManager toolCallingManager) {
        this.defaultClient = buildClient(builder.clone(), toolCallingManager, new LuceneToolIndex());
        this.strictClient = buildClient(builder.clone(), toolCallingManager, new LuceneToolIndex(5.0f));
    }

    private ChatClient buildClient(ChatClient.Builder builder, ToolCallingManager toolCallingManager,
                                   ToolIndex toolIndex) {
        ToolSearchToolCallingAdvisor toolSearch = ToolSearchToolCallingAdvisor.builder()
                .toolCallingManager(toolCallingManager)
                .toolIndex(toolIndex)
                .build();

        return builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .defaultAdvisors(toolSearch, new StepLogAdvisor())
                .defaultToolCallbacks(ToolCallbacks.from(new BankServiceTools()))
                .build();
    }

    @GetMapping("/tool-search/lucene")
    public String ask(@RequestParam String session, @RequestParam String message,
                      @RequestParam(defaultValue = "false") boolean strict) {
        ChatClient chatClient = strict ? strictClient : defaultClient;
        return chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, session))
                .call()
                .content();
    }
}
