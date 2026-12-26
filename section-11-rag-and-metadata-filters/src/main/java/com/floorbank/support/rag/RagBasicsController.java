package com.floorbank.support.rag;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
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
public class RagBasicsController {

    private static final String PROMPT = """
            Answer the customer's question using only the Floor Bank policy text below.
            If the answer is not in the text, say that you don't know.
            Answer in two sentences at most.

            Policy text:
            %s

            Question: %s""";

    private final ChatClient chatClient;
    private final PgVectorStore policyChunks;

    public RagBasicsController(OpenAiChatModel chatModel, VectorStore vectorStore,
                               EmbeddingModel embeddingModel) {
        this.chatClient = ChatClient.create(chatModel);
        JdbcTemplate jdbcTemplate = vectorStore.<JdbcTemplate>getNativeClient().orElseThrow();
        this.policyChunks = PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName("policy_chunks")
                .dimensions(1536)
                .build();
        this.policyChunks.afterPropertiesSet();
    }

    @GetMapping("/rag/plain")
    public RagAnswer plain(@RequestParam String question) {
        String answer = chatClient.prompt()
                .user(question + " Answer in two sentences at most.")
                .call()
                .content();
        return new RagAnswer(answer, List.of());
    }

    @GetMapping("/rag/manual")
    public RagAnswer manual(@RequestParam String question) {
        List<Document> chunks = policyChunks.similaritySearch(SearchRequest.builder()
                .query(question)
                .topK(2)
                .build());

        String context = chunks.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        String answer = chatClient.prompt()
                .user(PROMPT.formatted(context, question))
                .call()
                .content();

        List<String> sources = chunks.stream()
                .map(chunk -> (String) chunk.getMetadata().get("source"))
                .toList();
        return new RagAnswer(answer, sources);
    }

    public record RagAnswer(String answer, List<String> sources) {
    }
}
