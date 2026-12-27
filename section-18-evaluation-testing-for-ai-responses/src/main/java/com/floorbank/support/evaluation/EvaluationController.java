package com.floorbank.support.evaluation;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.evaluation.FactCheckingEvaluator;
import org.springframework.ai.chat.evaluation.RelevancyEvaluator;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EvaluationController {

    private static final String PROMPT = """
            Answer the customer's question using only the Floor Bank policy text below.
            If the answer is not in the text, say that you don't know.
            Answer in one sentence.

            Policy text:
            %s

            Question: %s""";

    private final ChatClient chatClient;
    private final PgVectorStore policyChunks;
    private final RelevancyEvaluator relevancy;
    private final FactCheckingEvaluator factCheck;

    public EvaluationController(OpenAiChatModel chatModel, VectorStore vectorStore,
                                EmbeddingModel embeddingModel) {
        this.chatClient = ChatClient.create(chatModel);
        JdbcTemplate jdbcTemplate = vectorStore.<JdbcTemplate>getNativeClient().orElseThrow();
        this.policyChunks = PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName("policy_chunks")
                .dimensions(1536)
                .build();
        this.policyChunks.afterPropertiesSet();
        ChatClient.Builder judge = ChatClient.builder(chatModel);
        this.relevancy = RelevancyEvaluator.builder().chatClientBuilder(judge).build();
        this.factCheck = FactCheckingEvaluator.builder(judge).build();
    }

    @GetMapping("/evaluation/ask")
    public Report ask(@RequestParam String question) {
        List<Document> chunks = retrieve(question);
        String answer = chatClient.prompt()
                .user(PROMPT.formatted(text(chunks), question))
                .call()
                .content();
        return evaluate(question, chunks, answer);
    }

    @GetMapping("/evaluation/check")
    public Report check(@RequestParam String question, @RequestParam String answer) {
        return evaluate(question, retrieve(question), answer);
    }

    private Report evaluate(String question, List<Document> chunks, String answer) {
        EvaluationRequest request = new EvaluationRequest(question, chunks, answer);
        EvaluationResponse relevant = relevancy.evaluate(request);
        EvaluationResponse supported = factCheck.evaluate(request);
        return new Report(question, answer, sources(chunks),
                new Verdict(relevant.isPass(), relevant.getScore()),
                new Verdict(supported.isPass(), supported.getScore()));
    }

    private List<Document> retrieve(String question) {
        return policyChunks.similaritySearch(SearchRequest.builder().query(question).topK(2).build());
    }

    private String text(List<Document> chunks) {
        return chunks.stream().map(Document::getText).collect(Collectors.joining("\n\n"));
    }

    private List<String> sources(List<Document> chunks) {
        return chunks.stream().map(chunk -> (String) chunk.getMetadata().get("source")).toList();
    }

    public record Verdict(boolean pass, float score) {
    }

    public record Report(String question, String answer, List<String> sources,
                         Verdict relevancy, Verdict factCheck) {
    }
}
