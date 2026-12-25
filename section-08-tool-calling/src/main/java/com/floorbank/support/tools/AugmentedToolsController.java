package com.floorbank.support.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.augment.AugmentedToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AugmentedToolsController {

    private static final Logger log = LoggerFactory.getLogger(AugmentedToolsController.class);

    public record ToolReasoning(
            @ToolParam(description = "Why you are calling this tool, in one short sentence") String reason,
            @ToolParam(description = "How sure you are that this tool can answer, from 0.0 to 1.0") double confidence) {
    }

    private final ChatClient chatClient;

    public AugmentedToolsController(ChatClient.Builder builder) {
        AugmentedToolCallbackProvider<ToolReasoning> branchTools = AugmentedToolCallbackProvider.<ToolReasoning>builder()
                .toolObject(new BranchTools())
                .argumentType(ToolReasoning.class)
                .argumentConsumer(event -> log.info("Reasoning for {}: {}",
                        event.toolDefinition().name(), event.arguments()))
                .removeExtraArgumentsAfterProcessing(true)
                .build();

        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .defaultToolCallbacks(branchTools)
                .build();
    }

    @GetMapping("/tools/augmented")
    public String ask(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }
}
