package com.floorbank.support.mcp;

import java.util.Arrays;
import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class McpChatController {

    private static final String SYSTEM = """
            You are the support assistant of Floor Bank, an Indian bank.
            Use the tools for branch details and deposit rates. Answer in at most three sentences.
            """;

    private final ChatClient chatClient;
    private final SyncMcpToolCallbackProvider mcpTools;

    public McpChatController(OpenAiChatModel chatModel, SyncMcpToolCallbackProvider mcpTools) {
        this.chatClient = ChatClient.create(chatModel);
        this.mcpTools = mcpTools;
    }

    @GetMapping("/mcp-chat/tools")
    public List<String> tools() {
        return Arrays.stream(mcpTools.getToolCallbacks())
                .map(tool -> tool.getToolDefinition().name())
                .toList();
    }

    @GetMapping("/mcp-chat/ask")
    public Answer ask(@RequestParam String question) {
        long start = System.currentTimeMillis();
        String reply = chatClient.prompt()
                .system(SYSTEM)
                .user(question)
                .toolCallbacks(mcpTools)
                .call()
                .content();
        return new Answer(reply, System.currentTimeMillis() - start);
    }

    public record Answer(String reply, long millis) {}
}
