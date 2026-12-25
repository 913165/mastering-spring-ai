package com.floorbank.support.toolsearch;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.toolsearch.ToolSearchToolCallingAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.toolsearch.index.lucene.LuceneToolIndex;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TuningController {

    private static final String SEARCH_RULES = """
            You can't see the bank's tools until you search for them with toolSearchTool.
            Use a short query in plain words, and ask for at most 2 results.
            If the user asks for two different things, search once for each.
            """;

    private final ChatClient defaultClient;
    private final ChatClient tunedClient;

    public TuningController(ChatClient.Builder builder, ToolCallingManager toolCallingManager) {
        ToolSearchToolCallingAdvisor defaultSearch = ToolSearchToolCallingAdvisor.builder()
                .toolCallingManager(toolCallingManager)
                .toolIndex(new LuceneToolIndex())
                .build();

        ToolSearchToolCallingAdvisor tunedSearch = ToolSearchToolCallingAdvisor.builder()
                .toolCallingManager(toolCallingManager)
                .toolIndex(new LuceneToolIndex())
                .maxResults(2)
                .systemMessageSuffix(SEARCH_RULES)
                .referenceToolNameAccumulation(true)
                .build();

        this.defaultClient = buildClient(builder.clone(), defaultSearch);
        this.tunedClient = buildClient(builder.clone(), tunedSearch);
    }

    private ChatClient buildClient(ChatClient.Builder builder, ToolSearchToolCallingAdvisor toolSearch) {
        return builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .defaultAdvisors(toolSearch, new StepLogAdvisor())
                .defaultToolCallbacks(ToolCallbacks.from(new BankServiceTools()))
                .build();
    }

    @GetMapping("/tool-search/tuning")
    public ToolSearchController.SearchCost ask(@RequestParam String session, @RequestParam String message,
                                              @RequestParam(defaultValue = "false") boolean tuned) {
        ChatClient chatClient = tuned ? tunedClient : defaultClient;
        ChatResponse response = chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, session))
                .call()
                .chatResponse();
        var usage = response.getMetadata().getUsage();
        return new ToolSearchController.SearchCost(response.getResult().getOutput().getText(),
                usage.getPromptTokens(), usage.getTotalTokens());
    }
}
