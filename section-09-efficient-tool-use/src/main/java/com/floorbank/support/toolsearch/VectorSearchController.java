package com.floorbank.support.toolsearch;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.toolsearch.ToolSearchToolCallingAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.toolsearch.index.vectorstore.VectorToolIndex;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class VectorSearchController {

    private final ChatClient chatClient;

    public VectorSearchController(ChatClient.Builder builder, ToolCallingManager toolCallingManager,
                                  EmbeddingModel embeddingModel) {
        VectorStore vectorStore = SimpleVectorStore.builder(embeddingModel).build();

        ToolSearchToolCallingAdvisor toolSearch = ToolSearchToolCallingAdvisor.builder()
                .toolCallingManager(toolCallingManager)
                .toolIndex(new VectorToolIndex(vectorStore))
                .build();

        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .defaultAdvisors(toolSearch, new StepLogAdvisor())
                .defaultToolCallbacks(ToolCallbacks.from(new BankServiceTools()))
                .build();
    }

    @GetMapping("/tool-search/vector")
    public String ask(@RequestParam String session, @RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, session))
                .call()
                .content();
    }
}
