package com.floorbank.support.etl;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PolicyIngestController {

    private final PgVectorStore chunkStore;
    private final JdbcTemplate jdbcTemplate;
    private final ResourcePatternResolver resolver;

    public PolicyIngestController(VectorStore vectorStore, EmbeddingModel embeddingModel,
                                  ResourcePatternResolver resolver) {
        this.jdbcTemplate = vectorStore.<JdbcTemplate>getNativeClient().orElseThrow();
        this.chunkStore = PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName("policy_chunks")
                .dimensions(1536)
                .initializeSchema(true)
                .build();
        this.chunkStore.afterPropertiesSet();
        this.resolver = resolver;
    }

    @GetMapping("/etl/ingest")
    public Ingested ingest() throws IOException {
        TokenTextSplitter splitter = TokenTextSplitter.builder().withChunkSize(100).build();
        Map<String, Integer> chunksPerFile = new TreeMap<>();

        for (Resource file : resolver.getResources("classpath:docs/*.txt")) {
            chunkStore.delete(new FilterExpressionBuilder().eq("source", file.getFilename()).build());

            List<Document> chunks = splitter.transform(new TextReader(file).read());
            chunkStore.write(chunks);
            chunksPerFile.put(file.getFilename(), chunks.size());
        }

        Integer rows = jdbcTemplate.queryForObject("SELECT count(*) FROM policy_chunks", Integer.class);
        return new Ingested(chunksPerFile, rows);
    }

    @GetMapping("/etl/search")
    public List<Hit> search(@RequestParam String query) {
        return chunkStore.similaritySearch(SearchRequest.builder().query(query).topK(2).build())
                .stream()
                .map(d -> new Hit((String) d.getMetadata().get("source"),
                        Math.round(d.getScore() * 1000) / 1000.0, d.getText()))
                .toList();
    }

    public record Ingested(Map<String, Integer> chunksPerFile, Integer rows) {
    }

    public record Hit(String source, double score, String text) {
    }
}
