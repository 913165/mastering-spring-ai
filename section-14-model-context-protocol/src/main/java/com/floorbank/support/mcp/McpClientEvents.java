package com.floorbank.support.mcp;

import io.modelcontextprotocol.spec.McpSchema.LoggingMessageNotification;
import io.modelcontextprotocol.spec.McpSchema.ProgressNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.mcp.annotation.McpLogging;
import org.springframework.ai.mcp.annotation.McpProgress;
import org.springframework.stereotype.Component;

@Component
public class McpClientEvents {

    private static final Logger log = LoggerFactory.getLogger(McpClientEvents.class);

    @McpLogging(clients = "floor-bank")
    public void onLog(LoggingMessageNotification notification) {
        log.info("MCP server log [{}]: {}", notification.level(), notification.data());
    }

    @McpProgress(clients = "floor-bank")
    public void onProgress(ProgressNotification notification) {
        log.info("MCP progress {} of {}: {}", notification.progress(), notification.total(), notification.message());
    }
}
