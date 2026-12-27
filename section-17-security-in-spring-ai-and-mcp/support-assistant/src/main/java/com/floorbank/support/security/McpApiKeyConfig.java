package com.floorbank.support.security;

import java.util.List;

import org.springaicommunity.mcp.security.server.apikey.ApiKeyEntityRepository;
import org.springaicommunity.mcp.security.server.apikey.memory.ApiKeyEntityImpl;
import org.springaicommunity.mcp.security.server.apikey.memory.InMemoryApiKeyEntityRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.springaicommunity.mcp.security.server.config.McpApiKeyConfigurer.mcpServerApiKey;
import static org.springaicommunity.mcp.security.server.config.McpServerOAuth2Configurer.mcpServerOAuth2;

@Configuration
public class McpApiKeyConfig {

    @Bean
    @Order(0)
    SecurityFilterChain mcpChain(HttpSecurity http,
            @Value("${floorbank.mcp.api-key}") String apiKey,
            @Value("${floorbank.mcp.issuer-uri}") String issuerUri) throws Exception {
        return http
                .securityMatcher("/mcp", "/mcp/**", "/.well-known/oauth-protected-resource/**")
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .csrf(csrf -> csrf.disable())
                .with(mcpServerApiKey(), key -> key.apiKeyRepository(apiKeys(apiKey)))
                .with(mcpServerOAuth2(), oauth -> oauth
                        .authorizationServer(issuerUri)
                        .validateAudienceClaim(true))
                .build();
    }

    private ApiKeyEntityRepository<ApiKeyEntityImpl> apiKeys(String apiKey) {
        String[] parts = apiKey.split("\\.");
        ApiKeyEntityImpl branchDesk = ApiKeyEntityImpl.builder()
                .id(parts[0])
                .secret(parts[1])
                .name("Floor Bank branch desk")
                .build();
        return new InMemoryApiKeyEntityRepository<>(List.of(branchDesk));
    }
}
