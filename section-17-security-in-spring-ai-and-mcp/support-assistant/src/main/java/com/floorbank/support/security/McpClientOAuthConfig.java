package com.floorbank.support.security;

import io.modelcontextprotocol.client.transport.customizer.McpSyncHttpClientRequestCustomizer;
import org.springaicommunity.mcp.security.client.sync.oauth2.http.client.OAuth2ClientCredentialsSyncHttpRequestCustomizer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.endpoint.RestClientClientCredentialsTokenResponseClient;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;

@Configuration
@ConditionalOnProperty(name = "floorbank.mcp.client-auth", havingValue = "oauth")
public class McpClientOAuthConfig {

    @Bean
    AuthorizedClientServiceOAuth2AuthorizedClientManager mcpClientManager(
            ClientRegistrationRepository registrations, OAuth2AuthorizedClientService authorizedClients,
            @Value("${floorbank.mcp.resource}") String resource) {
        var tokenClient = new RestClientClientCredentialsTokenResponseClient();
        tokenClient.setParametersCustomizer(params -> params.add("resource", resource));
        var provider = OAuth2AuthorizedClientProviderBuilder.builder()
                .clientCredentials(cc -> cc.accessTokenResponseClient(tokenClient))
                .build();
        var manager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(registrations, authorizedClients);
        manager.setAuthorizedClientProvider(provider);
        return manager;
    }

    @Bean
    McpSyncHttpClientRequestCustomizer bearerToken(AuthorizedClientServiceOAuth2AuthorizedClientManager mcpClientManager) {
        return new OAuth2ClientCredentialsSyncHttpRequestCustomizer(mcpClientManager, "floorbank-auth");
    }
}
