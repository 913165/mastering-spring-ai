package com.floorbank.support.assistant;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.ai.chat.cache.semantic.SemanticCache;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class PolicyAssistantController {

    private static final Map<String, String> PRODUCTS = Map.of(
            "fee-schedule.txt", "savings account",
            "home-loans.txt", "home loan",
            "debit-cards.txt", "debit card");

    private final PgVectorStore assistantChunks;
    private final ResourcePatternResolver resolver;
    private final SemanticCache semanticCache;
    private final ChatClient chatClient;
    private final FilterExpressionBuilder b = new FilterExpressionBuilder();

    public PolicyAssistantController(OpenAiChatModel chatModel, VectorStore vectorStore,
                                     EmbeddingModel embeddingModel, ResourcePatternResolver resolver,
                                     SemanticCache semanticCache) {
        JdbcTemplate jdbcTemplate = vectorStore.<JdbcTemplate>getNativeClient().orElseThrow();
        this.assistantChunks = PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName("assistant_chunks")
                .dimensions(1536)
                .initializeSchema(true)
                .build();
        this.assistantChunks.afterPropertiesSet();
        this.resolver = resolver;
        this.semanticCache = semanticCache;

        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem("You are the Floor Bank policy assistant. Answer in plain text, in two sentences at most.")
                .defaultAdvisors(
                        SemanticCacheAdvisor.builder()
                                .cache(semanticCache)
                                .scopeResolver(request -> (String) request.context().get("scope"))
                                .ttl(Duration.ofHours(1))
                                .build(),
                        RetrievalAugmentationAdvisor.builder()
                                .documentRetriever(VectorStoreDocumentRetriever.builder()
                                        .vectorStore(assistantChunks)
                                        .topK(3)
                                        .similarityThreshold(0.6)
                                        .build())
                                .build())
                .build();
    }

    @GetMapping("/policy-assistant/ingest")
    public Map<String, Integer> ingest() throws IOException {
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(100)
                .withMinChunkSizeChars(100)
                .build();
        Map<String, Integer> chunksPerProduct = new TreeMap<>();

        for (Resource file : resolver.getResources("classpath:docs/*.txt")) {
            String product = PRODUCTS.get(file.getFilename());
            assistantChunks.delete(b.eq("source", file.getFilename()).build());

            List<Document> chunks = splitter.apply(new TextReader(file).read());
            chunks.forEach(chunk -> chunk.getMetadata().put("product", product));
            assistantChunks.write(chunks);
            chunksPerProduct.put(product, chunks.size());
        }
        return chunksPerProduct;
    }

    @GetMapping("/policy-assistant/ask")
    public AssistantAnswer ask(@RequestParam String question,
                               @RequestParam(required = false) String product) {
        if (product != null && !PRODUCTS.containsValue(product)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown product");
        }
        String scope = "policy:" + (product == null ? "all" : product);

        long start = System.currentTimeMillis();
        ChatClientResponse response = chatClient.prompt()
                .advisors(a -> {
                    a.param("scope", scope);
                    if (product != null) {
                        a.param(VectorStoreDocumentRetriever.FILTER_EXPRESSION, b.eq("product", product).build());
                    }
                })
                .user(question)
                .call()
                .chatClientResponse();
        long millis = System.currentTimeMillis() - start;

        return new AssistantAnswer(response.chatResponse().getResult().getOutput().getText(),
                sources(response), !response.context().containsKey(RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT),
                millis);
    }

    @GetMapping("/policy-assistant/cache/clear")
    public String clearCache() {
        semanticCache.clear();
        return "Cache cleared";
    }

    @SuppressWarnings("unchecked")
    private List<Source> sources(ChatClientResponse response) {
        List<Document> documents = (List<Document>) response.context()
                .getOrDefault(RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT, List.of());
        return documents.stream()
                .map(document -> new Source((String) document.getMetadata().get("source"),
                        Math.round(document.getScore() * 1000) / 1000.0))
                .toList();
    }

    public record Source(String file, double score) {
    }

    public record AssistantAnswer(String answer, List<Source> sources, boolean cached, long millis) {
    }
}
