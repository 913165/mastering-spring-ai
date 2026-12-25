package com.floorbank.support.vector;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CleanupController {

    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;

    public CleanupController(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
        this.jdbcTemplate = vectorStore.<JdbcTemplate>getNativeClient().orElseThrow();
    }

    @GetMapping("/vector/cleanup/topics")
    public List<Map<String, Object>> topics() {
        return jdbcTemplate.queryForList(
                "SELECT metadata->>'topic' AS topic, count(*) AS rows FROM vector_store GROUP BY 1 ORDER BY 1");
    }

    @GetMapping("/vector/cleanup/retire")
    public String retire(@RequestParam String key) {
        String id = UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)).toString();
        vectorStore.delete(List.of(id));
        return "Retired " + key + ". Rows in vector_store: " + count();
    }

    @GetMapping("/vector/cleanup/topic")
    public String deleteTopic(@RequestParam String topic) {
        var filter = new FilterExpressionBuilder().eq("topic", topic).build();
        vectorStore.delete(filter);
        return "Deleted topic " + topic + ". Rows in vector_store: " + count();
    }

    private Integer count() {
        return jdbcTemplate.queryForObject("SELECT count(*) FROM vector_store", Integer.class);
    }
}
