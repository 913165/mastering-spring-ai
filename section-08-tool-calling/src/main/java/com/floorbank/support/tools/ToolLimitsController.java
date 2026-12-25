package com.floorbank.support.tools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.model.tool.ToolCallLimitBehavior;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ToolLimitsController {

    public record Answer(String text, String finishReason) {
    }

    private final ChatClient strictClient;
    private final ChatClient lenientClient;

    public ToolLimitsController(ChatClient.Builder builder) {
        ChatClient.Builder base = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .defaultTools(new ExchangeRateTools());

        ToolCallingManager strict = ToolCallingManager.builder()
                .maxCallsPerTool("exchangeRate", 3)
                .build();
        this.strictClient = base.clone()
                .defaultAdvisors(ToolCallingAdvisor.builder().toolCallingManager(strict).build())
                .build();

        ToolCallingManager lenient = ToolCallingManager.builder()
                .maxCallsPerTool("exchangeRate", 3)
                .onLimitExceeded(ToolCallLimitBehavior.RETURN_ERROR_RESPONSE)
                .build();
        this.lenientClient = base.clone()
                .defaultAdvisors(ToolCallingAdvisor.builder().toolCallingManager(lenient).build())
                .build();
    }

    @GetMapping("/tools/limits/strict")
    public Answer strict(@RequestParam String message) {
        return answer(strictClient.prompt().user(message).call().chatResponse());
    }

    @GetMapping("/tools/limits/lenient")
    public Answer lenient(@RequestParam String message) {
        return answer(lenientClient.prompt().user(message).call().chatResponse());
    }

    private Answer answer(ChatResponse response) {
        return new Answer(response.getResult().getOutput().getText(),
                response.getResult().getMetadata().getFinishReason());
    }
}
