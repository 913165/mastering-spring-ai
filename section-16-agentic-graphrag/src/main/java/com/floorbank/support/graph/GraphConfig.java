package com.floorbank.support.graph;

import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.neo4j.Neo4jVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GraphConfig {

    @Bean(destroyMethod = "close")
    public Driver graphDriver(@Value("${floorbank.graph.uri}") String uri,
                              @Value("${floorbank.graph.username}") String username,
                              @Value("${floorbank.graph.password}") String password) {
        return GraphDatabase.driver(uri, AuthTokens.basic(username, password));
    }

    @Bean(defaultCandidate = false)
    public Neo4jVectorStore graphPolicyStore(Driver graphDriver, EmbeddingModel embeddingModel) {
        return Neo4jVectorStore.builder(graphDriver, embeddingModel)
                .label("PolicyChunk")
                .indexName("policy-chunk-index")
                .embeddingDimension(1536)
                .initializeSchema(true)
                .build();
    }
}
