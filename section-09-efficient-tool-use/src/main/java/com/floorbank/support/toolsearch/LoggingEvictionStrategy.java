package com.floorbank.support.toolsearch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.toolsearch.eviction.ToolIndexEvictionStrategy;

import java.util.Set;

public class LoggingEvictionStrategy implements ToolIndexEvictionStrategy {

    private static final Logger log = LoggerFactory.getLogger(LoggingEvictionStrategy.class);

    private final ToolIndexEvictionStrategy delegate;

    public LoggingEvictionStrategy(ToolIndexEvictionStrategy delegate) {
        this.delegate = delegate;
    }

    @Override
    public Set<String> onAccess(String sessionId) {
        Set<String> toEvict = delegate.onAccess(sessionId);
        if (!toEvict.isEmpty()) {
            log.info("Session {} is active, evicting {}", sessionId, toEvict);
        }
        return toEvict;
    }

    @Override
    public void onRemoved(String sessionId) {
        log.info("Tool index removed for session {}", sessionId);
        delegate.onRemoved(sessionId);
    }
}
