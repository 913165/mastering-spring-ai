package com.floorbank.support.rag;

import java.time.Duration;

import org.springframework.ai.chat.cache.semantic.SemanticCache;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CachedRagController {

    private static final String SCOPE = "scope";

    private final ChatClient chatClient;
    private final SemanticCache semanticCache;

    public CachedRagController(OpenAiChatModel chatModel, VectorStore vectorStore,
                               EmbeddingModel embeddingModel, SemanticCache semanticCache) {
        JdbcTemplate jdbcTemplate = vectorStore.<JdbcTemplate>getNativeClient().orElseThrow();
        PgVectorStore policyChunks = PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName("policy_chunks")
                .dimensions(1536)
                .build();
        policyChunks.afterPropertiesSet();
        this.semanticCache = semanticCache;

        SemanticCacheAdvisor cacheAdvisor = SemanticCacheAdvisor.builder()
                .cache(semanticCache)
                .scopeResolver(request -> (String) request.context().get(SCOPE))
                .ttl(Duration.ofHours(1))
                .build();

        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem("You are the Floor Bank help desk. Answer in plain text, in two sentences at most.")
                .defaultAdvisors(cacheAdvisor,
                        QuestionAnswerAdvisor.builder(policyChunks)
                                .searchRequest(SearchRequest.builder().topK(2).build())
                                .build())
                .build();
    }

    @GetMapping("/rag/cached")
    public CachedAnswer ask(@RequestParam String question) {
        long start = System.currentTimeMillis();
        String answer = chatClient.prompt()
                .advisors(a -> a.param(SCOPE, "policy-faq"))
                .user(question)
                .call()
                .content();
        return new CachedAnswer(answer, System.currentTimeMillis() - start);
    }

    @GetMapping("/rag/cached/clear")
    public String clear() {
        semanticCache.clear();
        return "Cache cleared";
    }

    public record CachedAnswer(String answer, long millis) {
    }
}
