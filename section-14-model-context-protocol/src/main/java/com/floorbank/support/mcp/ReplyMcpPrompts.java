package com.floorbank.support.mcp;

import java.util.List;

import io.modelcontextprotocol.spec.McpSchema.GetPromptResult;
import io.modelcontextprotocol.spec.McpSchema.PromptMessage;
import io.modelcontextprotocol.spec.McpSchema.Role;
import io.modelcontextprotocol.spec.McpSchema.TextContent;

import org.springframework.ai.mcp.annotation.McpArg;
import org.springframework.ai.mcp.annotation.McpPrompt;
import org.springframework.stereotype.Component;

@Component
public class ReplyMcpPrompts {

    @McpPrompt(name = "complaint-reply",
            description = "A polite reply to a customer complaint about a Floor Bank branch")
    public GetPromptResult complaintReply(
            @McpArg(name = "customerName", description = "The customer's full name", required = true) String customerName,
            @McpArg(name = "branch", description = "The branch the complaint is about", required = true) String branch,
            @McpArg(name = "issue", description = "What went wrong, in a few words", required = true) String issue) {
        String text = """
                Write a short, polite reply from Floor Bank to %s about their visit to our %s branch.
                The problem: %s.
                Apologise once, say what we will do next, and give no promises about money.
                Keep it under 80 words.
                """.formatted(customerName, branch, issue);
        return GetPromptResult.builder(List.of(new PromptMessage(Role.USER, TextContent.builder(text).build())))
                .description("Complaint reply for " + customerName)
                .build();
    }
}
