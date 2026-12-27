package com.floorbank.support.security;

import io.modelcontextprotocol.client.transport.customizer.McpSyncHttpClientRequestCustomizer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "floorbank.mcp.client-auth", havingValue = "key", matchIfMissing = true)
public class McpClientKeyConfig {

    @Bean
    McpSyncHttpClientRequestCustomizer apiKeyHeader(@Value("${floorbank.mcp.api-key}") String apiKey) {
        return (builder, method, endpoint, body, context) -> builder.header("X-API-Key", apiKey);
    }
}
