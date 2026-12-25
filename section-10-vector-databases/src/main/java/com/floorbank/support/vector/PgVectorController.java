package com.floorbank.support.vector;

import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PgVectorController {

    private final VectorStore vectorStore;

    public PgVectorController(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @GetMapping("/vector/pg/load")
    public String load() {
        List<Document> faqs = List.of(
                new Document("Opening a savings account needs an Aadhaar card, a PAN card and one photograph.", Map.of("topic", "accounts")),
                new Document("A regular savings account needs a minimum balance of 5,000 rupees.", Map.of("topic", "accounts")),
                new Document("NEFT transfers are processed in half-hourly batches, all day, every day.", Map.of("topic", "payments")),
                new Document("A demand draft can be cancelled at the issuing branch, with the original draft.", Map.of("topic", "branch")),
                new Document("Lockers are given out from a waiting list kept at each branch.", Map.of("topic", "branch")),
                new Document("Mobile banking can be reset with your debit card and registered mobile number.", Map.of("topic", "digital")));
        vectorStore.add(faqs);
        return "Stored " + faqs.size() + " documents in PgVector";
    }

    @GetMapping("/vector/pg/search")
    public List<String> search(@RequestParam String query) {
        return vectorStore.similaritySearch(SearchRequest.builder().query(query).topK(2).build())
                .stream()
                .map(Document::getText)
                .toList();
    }
}
