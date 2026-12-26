package com.floorbank.support.mcp;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.stereotype.Component;

@Component
public class StatementMcpTools {

    @McpTool(name = "prepare_statement",
            description = "Prepare a Floor Bank account statement for the last few months. Takes a few seconds.")
    public String prepareStatement(McpSyncRequestContext context,
            @McpToolParam(description = "Account number, for example FB-1029-4471") String account,
            @McpToolParam(description = "Number of months, from 1 to 6") int months) throws InterruptedException {
        context.info("Preparing a " + months + " month statement for " + account);
        for (int month = 1; month <= months; month++) {
            Thread.sleep(600);
            int done = month;
            context.progress(p -> p.progress(done).total(months).message("Month " + done + " of " + months));
        }
        context.info("Statement ready for " + account);
        return "Statement for " + account + ", last " + months + " months: 42 transactions, ready to download.";
    }
}
