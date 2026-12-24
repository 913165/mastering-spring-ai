package com.floorbank.support.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeskClientsConfig {

    @Bean
    public ChatClient triageClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("Classify the Floor Bank customer message as CARD, UPI, LOAN or OTHER. Reply with one word.")
                .defaultOptions(OpenAiChatOptions.builder().model("gpt-5.4-mini"))
                .build();
    }

    @Bean
    public ChatClient expertClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("You are a senior Floor Bank support expert. Answer in three sentences.")
                .defaultOptions(OpenAiChatOptions.builder().model("gpt-5.4"))
                .build();
    }
}
