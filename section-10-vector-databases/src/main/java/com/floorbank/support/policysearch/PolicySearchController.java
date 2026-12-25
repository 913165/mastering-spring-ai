package com.floorbank.support.policysearch;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.floorbank.support.policysearch.PolicyLibrary.Policy;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/policy-search")
public class PolicySearchController {

    private final PgVectorStore policyStore;
    private final JdbcTemplate jdbcTemplate;

    public PolicySearchController(VectorStore vectorStore, EmbeddingModel embeddingModel) {
        this.jdbcTemplate = vectorStore.<JdbcTemplate>getNativeClient().orElseThrow();
        this.policyStore = PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName("policy_library")
                .dimensions(1536)
                .initializeSchema(true)
                .build();
        this.policyStore.afterPropertiesSet();
    }

    @GetMapping("/load")
    public String load() {
        List<Document> documents = PolicyLibrary.POLICIES.stream()
                .map(PolicySearchController::toDocument)
                .toList();
        policyStore.add(documents);
        Integer rows = jdbcTemplate.queryForObject("SELECT count(*) FROM policy_library", Integer.class);
        return "Loaded " + documents.size() + " policies. Rows in policy_library: " + rows;
    }

    @GetMapping("/search")
    public List<PolicyHit> search(@RequestParam String query,
                                  @RequestParam(defaultValue = "") String category,
                                  @RequestParam(defaultValue = "0.75") double threshold) {
        SearchRequest.Builder request = SearchRequest.builder()
                .query(query)
                .topK(3)
                .similarityThreshold(threshold);
        if (!category.isBlank()) {
            request.filterExpression(new FilterExpressionBuilder().eq("category", category).build());
        }
        return policyStore.similaritySearch(request.build())
                .stream()
                .map(PolicySearchController::toHit)
                .toList();
    }

    private static Document toDocument(Policy policy) {
        String id = UUID.nameUUIDFromBytes(policy.code().getBytes(StandardCharsets.UTF_8)).toString();
        return new Document(id, policy.text(),
                Map.of("code", policy.code(), "category", policy.category(), "title", policy.title()));
    }

    private static PolicyHit toHit(Document document) {
        Map<String, Object> metadata = document.getMetadata();
        return new PolicyHit((String) metadata.get("code"), (String) metadata.get("title"),
                (String) metadata.get("category"), Math.round(document.getScore() * 1000) / 1000.0,
                document.getText());
    }

    public record PolicyHit(String code, String title, String category, double score, String text) {
    }
}
