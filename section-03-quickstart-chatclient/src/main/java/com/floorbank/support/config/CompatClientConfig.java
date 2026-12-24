package com.floorbank.support.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CompatClientConfig {

    @Bean
    public ChatClient compatClient(@Value("${spring.ai.anthropic.api-key}") String apiKey) {
        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .options(OpenAiChatOptions.builder()
                        .baseUrl("https://api.anthropic.com/v1/")
                        .apiKey(apiKey)
                        .model("claude-haiku-4-5")
                        .maxTokens(300)
                        .build())
                .build();

        return ChatClient.builder(chatModel)
                .defaultSystem("You are the Floor Bank support assistant. Answer in two sentences.")
                .build();
    }
}
