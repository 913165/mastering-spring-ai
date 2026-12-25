package com.floorbank.support.toolsearch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.toolsearch.ToolIndex;
import org.springframework.ai.tool.toolsearch.ToolReference;
import org.springframework.ai.tool.toolsearch.ToolSearchRequest;
import org.springframework.ai.tool.toolsearch.ToolSearchResponse;

import java.util.List;

public class LoggingToolIndex implements ToolIndex {

    private static final Logger log = LoggerFactory.getLogger(LoggingToolIndex.class);

    private final ToolIndex delegate;

    public LoggingToolIndex(ToolIndex delegate) {
        this.delegate = delegate;
    }

    @Override
    public ToolSearchResponse search(ToolSearchRequest request) {
        ToolSearchResponse response = delegate.search(request);
        List<String> found = response.toolReferences().stream()
                .map(tool -> String.format("%s (%.2f)", tool.toolName(), tool.relevanceScore()))
                .toList();
        log.info("Search \"{}\" found {}", request.query(), found);
        return response;
    }

    @Override
    public void indexTool(String sessionId, ToolReference toolReference) {
        delegate.indexTool(sessionId, toolReference);
    }

    @Override
    public void indexTools(String sessionId, List<ToolReference> toolReferences) {
        delegate.indexTools(sessionId, toolReferences);
    }

    @Override
    public void clearIndex(String sessionId) {
        delegate.clearIndex(sessionId);
    }
}
