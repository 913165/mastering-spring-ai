package com.floorbank.support.vector;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.BatchingStrategy;

public class LoggingBatchingStrategy implements BatchingStrategy {

    private static final Logger log = LoggerFactory.getLogger(LoggingBatchingStrategy.class);

    private final BatchingStrategy delegate;

    public LoggingBatchingStrategy(BatchingStrategy delegate) {
        this.delegate = delegate;
    }

    @Override
    public List<List<Document>> batch(List<Document> documents) {
        List<List<Document>> batches = delegate.batch(documents);
        log.info("{} documents split into {} embedding calls: {}", documents.size(), batches.size(),
                batches.stream().map(List::size).toList());
        return batches;
    }
}
