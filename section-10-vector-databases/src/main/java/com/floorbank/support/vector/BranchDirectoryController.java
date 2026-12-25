package com.floorbank.support.vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.knuddels.jtokkit.api.EncodingType;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.TokenCountBatchingStrategy;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BranchDirectoryController {

    private static final List<String> CITIES = List.of("Mumbai", "Pune", "Delhi", "Chennai", "Kolkata",
            "Bengaluru", "Hyderabad", "Ahmedabad", "Jaipur", "Lucknow", "Kochi", "Nagpur");

    private static final List<String> SERVICES = List.of("has a locker vault", "is open on Saturdays until 1 pm",
            "has a cash deposit machine", "exchanges foreign currency", "has wheelchair access",
            "has a home loan desk", "issues demand drafts on the same day", "has a senior citizens' counter");

    private final PgVectorStore branchStore;

    public BranchDirectoryController(VectorStore vectorStore, EmbeddingModel embeddingModel) {
        JdbcTemplate jdbcTemplate = vectorStore.<JdbcTemplate>getNativeClient().orElseThrow();

        this.branchStore = PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName("branch_directory")
                .dimensions(1536)
                .initializeSchema(true)
                .removeExistingVectorStoreTable(true)
                .batchingStrategy(new LoggingBatchingStrategy(
                        new TokenCountBatchingStrategy(EncodingType.CL100K_BASE, 2000, 0.1)))
                .build();
        this.branchStore.afterPropertiesSet();
    }

    @GetMapping("/vector/branches/load")
    public String load() {
        List<Document> branches = new ArrayList<>();
        for (int i = 0; i < 300; i++) {
            String city = CITIES.get(i % CITIES.size());
            String service = SERVICES.get((i / CITIES.size()) % SERVICES.size());
            branches.add(new Document("Floor Bank branch FB-" + (101 + i) + " in " + city + " " + service + ".",
                    Map.of("city", city)));
        }
        branchStore.add(branches);
        return "Stored " + branches.size() + " branches";
    }

    @GetMapping("/vector/branches/search")
    public List<String> search(@RequestParam String query) {
        return branchStore.similaritySearch(SearchRequest.builder().query(query).topK(3).build())
                .stream()
                .map(Document::getText)
                .toList();
    }
}
