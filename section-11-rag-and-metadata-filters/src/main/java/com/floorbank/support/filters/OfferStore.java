package com.floorbank.support.filters;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class OfferStore {

    private final PgVectorStore store;

    public OfferStore(VectorStore vectorStore, EmbeddingModel embeddingModel) {
        JdbcTemplate jdbcTemplate = vectorStore.<JdbcTemplate>getNativeClient().orElseThrow();
        this.store = PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName("product_offers")
                .dimensions(1536)
                .initializeSchema(true)
                .build();
        this.store.afterPropertiesSet();
    }

    public PgVectorStore get() {
        return store;
    }
}
