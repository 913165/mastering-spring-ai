package com.floorbank.support.rag;

import java.util.List;
import java.util.Set;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ScopedRagController {

    private static final Set<String> PRODUCTS = Set.of("savings account", "home loan", "debit card");

    private final ChatClient chatClient;
    private final Advisor rag;
    private final FilterExpressionBuilder b = new FilterExpressionBuilder();

    public ScopedRagController(OpenAiChatModel chatModel, VectorStore vectorStore,
                               EmbeddingModel embeddingModel) {
        JdbcTemplate jdbcTemplate = vectorStore.<JdbcTemplate>getNativeClient().orElseThrow();
        PgVectorStore enrichedChunks = PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName("enriched_chunks")
                .dimensions(1536)
                .build();
        enrichedChunks.afterPropertiesSet();
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem("You are the Floor Bank help desk. Answer in plain text, in three short sentences at most.")
                .build();

        this.rag = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .vectorStore(enrichedChunks)
                        .topK(3)
                        .build())
                .build();
    }

    @GetMapping("/rag/scoped/all")
    public ScopedAnswer all(@RequestParam String question) {
        return ask(question, null);
    }

    @GetMapping("/rag/scoped/page")
    public ScopedAnswer page(@RequestParam String question, @RequestParam String product) {
        check(List.of(product));
        return ask(question, b.eq("product", product).build());
    }

    @GetMapping("/rag/scoped/customer")
    public ScopedAnswer customer(@RequestParam String question, @RequestParam List<String> products) {
        check(products);
        return ask(question, b.in("product", products.toArray()).build());
    }

    private void check(List<String> products) {
        if (!PRODUCTS.containsAll(products)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown product");
        }
    }

    @SuppressWarnings("unchecked")
    private ScopedAnswer ask(String question, Filter.Expression filter) {
        ChatClientResponse response = chatClient.prompt()
                .advisors(rag)
                .advisors(a -> {
                    if (filter != null) {
                        a.param(VectorStoreDocumentRetriever.FILTER_EXPRESSION, filter);
                    }
                })
                .user(question)
                .call()
                .chatClientResponse();

        List<Document> documents = (List<Document>) response.context()
                .getOrDefault(RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT, List.of());
        List<Source> sources = documents.stream()
                .map(document -> new Source((String) document.getMetadata().get("product"),
                        Math.round(document.getScore() * 1000) / 1000.0))
                .toList();

        String answer = response.chatResponse().getResult().getOutput().getText();
        return new ScopedAnswer(answer, sources);
    }

    public record Source(String product, double score) {
    }

    public record ScopedAnswer(String answer, List<Source> sources) {
    }
}
