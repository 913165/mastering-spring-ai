package com.floorbank.support.mcp;

import java.util.List;

import org.springframework.ai.mcp.annotation.McpComplete;
import org.springframework.stereotype.Component;

@Component
public class BranchMcpCompletions {

    private static final List<String> BRANCHES = List.of(
            "Andheri West", "Powai", "Vashi", "Koregaon Park", "Hinjewadi");

    @McpComplete(prompt = "complaint-reply")
    public List<String> completeBranch(String prefix) {
        return BRANCHES.stream()
                .filter(branch -> branch.toLowerCase().startsWith(prefix.toLowerCase()))
                .toList();
    }
}
