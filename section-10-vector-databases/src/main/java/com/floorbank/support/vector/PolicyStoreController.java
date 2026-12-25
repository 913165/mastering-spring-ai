package com.floorbank.support.vector;

import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PolicyStoreController {

    private final VectorStore vectorStore;

    public PolicyStoreController(EmbeddingModel embeddingModel) {
        this.vectorStore = SimpleVectorStore.builder(embeddingModel).build();
    }

    @GetMapping("/vector/store/load")
    public String load() {
        List<Document> policies = List.of(
                new Document("A lost or stolen debit card can be blocked in the app, or by calling 1800 200 3000.", Map.of("topic", "cards")),
                new Document("A replacement debit card costs 250 rupees and arrives in five working days.", Map.of("topic", "cards")),
                new Document("Closing a fixed deposit early earns 1 percent less than the agreed rate.", Map.of("topic", "deposits")),
                new Document("Senior citizens earn an extra 0.5 percent on fixed deposits.", Map.of("topic", "deposits")),
                new Document("A home loan can be prepaid at any time, with no charge on a floating rate.", Map.of("topic", "loans")),
                new Document("Cheque deposits made before 2 pm are cleared on the next working day.", Map.of("topic", "branch")));
        vectorStore.add(policies);
        return "Added " + policies.size() + " policies";
    }

    @GetMapping("/vector/store/search")
    public List<Hit> search(@RequestParam String query,
                            @RequestParam(defaultValue = "4") int topK,
                            @RequestParam(defaultValue = "0.0") double threshold) {
        SearchRequest request = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(threshold)
                .build();
        return vectorStore.similaritySearch(request).stream()
                .map(doc -> new Hit(doc.getText(), doc.getMetadata().get("topic"), doc.getScore()))
                .toList();
    }

    public record Hit(String text, Object topic, Double score) {}
}
