package com.floorbank.support.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.tool.execution.ToolExecutionExceptionProcessor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ToolErrorsController {

    private static final Logger log = LoggerFactory.getLogger(ToolErrorsController.class);

    private final ChatClient defaultClient;
    private final ChatClient safeClient;

    public ToolErrorsController(ChatClient.Builder builder) {
        ChatClient.Builder base = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .defaultTools(new LoanStatusTools());
        this.defaultClient = base.clone().build();

        ToolExecutionExceptionProcessor safeErrors = exception -> {
            log.warn("Tool {} failed: {}", exception.getToolDefinition().name(), exception.getMessage());
            if (exception.getCause() instanceof IllegalArgumentException) {
                return exception.getMessage();
            }
            return "The loan system is not available right now. Ask the customer to try again later.";
        };
        ToolCallingManager toolCallingManager = ToolCallingManager.builder()
                .toolExecutionExceptionProcessor(safeErrors)
                .build();
        this.safeClient = base.clone()
                .defaultAdvisors(ToolCallingAdvisor.builder().toolCallingManager(toolCallingManager).build())
                .build();
    }

    @GetMapping("/tools/errors/default")
    public String withDefault(@RequestParam String message) {
        return defaultClient.prompt().user(message).call().content();
    }

    @GetMapping("/tools/errors/safe")
    public String withSafeErrors(@RequestParam String message) {
        return safeClient.prompt().user(message).call().content();
    }
}
