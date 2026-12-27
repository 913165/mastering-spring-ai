package com.floorbank.support.evaluation;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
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
public class ScoringController {

    private final PgVectorStore policyChunks;
    private final ScoringEvaluator scoring;

    public ScoringController(OpenAiChatModel chatModel, VectorStore vectorStore,
                             EmbeddingModel embeddingModel) {
        JdbcTemplate jdbcTemplate = vectorStore.<JdbcTemplate>getNativeClient().orElseThrow();
        this.policyChunks = PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName("policy_chunks")
                .dimensions(1536)
                .build();
        this.policyChunks.afterPropertiesSet();
        this.scoring = new ScoringEvaluator(ChatClient.builder(chatModel), 4);
    }

    @GetMapping("/evaluation/score")
    public Score score(@RequestParam String question, @RequestParam String answer) {
        List<Document> chunks = policyChunks.similaritySearch(
                SearchRequest.builder().query(question).topK(2).build());
        EvaluationResponse result = scoring.evaluate(new EvaluationRequest(question, chunks, answer));
        return new Score(question, answer, result.isPass(), result.getScore(), result.getFeedback());
    }

    public record Score(String question, String answer, boolean pass, float score, String reason) {
    }
}
