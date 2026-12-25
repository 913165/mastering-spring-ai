package com.floorbank.support.vector;

import java.util.List;

import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PgSearchController {

    private final VectorStore vectorStore;

    public PgSearchController(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @GetMapping("/vector/pg/find")
    public List<Found> find(@RequestParam String query,
                            @RequestParam(defaultValue = "4") int topK,
                            @RequestParam(defaultValue = "0.0") double threshold) {
        SearchRequest request = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(threshold)
                .build();
        return vectorStore.similaritySearch(request).stream()
                .map(doc -> new Found(doc.getText(), doc.getScore(), doc.getMetadata().get("distance")))
                .toList();
    }

    public record Found(String text, Double score, Object distance) {}
}
