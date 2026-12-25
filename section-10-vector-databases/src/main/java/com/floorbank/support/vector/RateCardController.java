package com.floorbank.support.vector;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.IntStream;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.EmbeddedDocument;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RateCardController {

    private final VectorStore vectorStore;
    private final EmbeddingModel embeddingModel;
    private final JdbcTemplate jdbcTemplate;

    public RateCardController(VectorStore vectorStore, EmbeddingModel embeddingModel) {
        this.vectorStore = vectorStore;
        this.embeddingModel = embeddingModel;
        this.jdbcTemplate = vectorStore.<JdbcTemplate>getNativeClient().orElseThrow();
    }

    @GetMapping("/vector/rates/sync")
    public String sync(@RequestParam(defaultValue = "7.1") double fdRate) {
        List<Document> rates = List.of(
                rate("fd-12-months", "A 12 month fixed deposit earns " + fdRate + " percent a year."),
                rate("rd-24-months", "A 24 month recurring deposit earns 6.8 percent a year."),
                rate("savings", "Savings accounts earn 3 percent a year on balances above 1 lakh rupees."));

        List<float[]> vectors = embeddingModel.embed(rates.stream().map(Document::getText).toList());

        List<EmbeddedDocument> entries = IntStream.range(0, rates.size())
                .mapToObj(i -> new EmbeddedDocument(rates.get(i), vectors.get(i)))
                .toList();
        vectorStore.upsert(entries);

        Integer rows = jdbcTemplate.queryForObject("SELECT count(*) FROM vector_store", Integer.class);
        return "Synced " + entries.size() + " rates. Rows in vector_store: " + rows;
    }

    @GetMapping("/vector/rates/search")
    public List<String> search(@RequestParam String query) {
        return vectorStore.similaritySearch(SearchRequest.builder().query(query).topK(1).build())
                .stream()
                .map(Document::getText)
                .toList();
    }

    private static Document rate(String key, String text) {
        String id = UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)).toString();
        return new Document(id, text, Map.of("topic", "rates"));
    }
}
