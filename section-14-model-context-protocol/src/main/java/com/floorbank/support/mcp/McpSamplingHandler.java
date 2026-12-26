package com.floorbank.support.mcp;

import java.util.stream.Collectors;

import io.modelcontextprotocol.spec.McpSchema.CreateMessageRequest;
import io.modelcontextprotocol.spec.McpSchema.CreateMessageResult;
import io.modelcontextprotocol.spec.McpSchema.Role;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.annotation.McpSampling;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.stereotype.Component;

@Component
public class McpSamplingHandler {

    private static final Logger log = LoggerFactory.getLogger(McpSamplingHandler.class);

    private final ChatClient chatClient;

    public McpSamplingHandler(OpenAiChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    @McpSampling(clients = "floor-bank")
    public CreateMessageResult sample(CreateMessageRequest request) {
        String userText = request.messages().stream()
                .map(message -> ((TextContent) message.content()).text())
                .collect(Collectors.joining("\n"));
        log.info("Sampling request from the server: {}", userText);
        String reply = chatClient.prompt()
                .system(request.systemPrompt() != null ? request.systemPrompt() : "")
                .user(userText)
                .call()
                .content();
        return CreateMessageResult.builder(Role.ASSISTANT, reply, "openai")
                .stopReason(CreateMessageResult.StopReason.END_TURN)
                .build();
    }
}
