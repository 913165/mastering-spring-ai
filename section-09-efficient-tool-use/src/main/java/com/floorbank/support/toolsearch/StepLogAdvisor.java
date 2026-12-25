package com.floorbank.support.toolsearch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.model.tool.ToolCallingChatOptions;

import java.util.List;

public class StepLogAdvisor implements CallAdvisor {

    private static final Logger log = LoggerFactory.getLogger(StepLogAdvisor.class);

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        List<String> tools = List.of();
        if (request.prompt().getOptions() instanceof ToolCallingChatOptions options
                && options.getToolCallbacks() != null) {
            tools = options.getToolCallbacks().stream()
                    .map(callback -> callback.getToolDefinition().name())
                    .toList();
        }
        log.info("Model call, tools sent: {}", tools);

        ChatClientResponse response = chain.nextCall(request);

        AssistantMessage output = response.chatResponse().getResult().getOutput();
        if (output.hasToolCalls()) {
            output.getToolCalls().forEach(call -> log.info("Model asks for {} {}", call.name(), call.arguments()));
        }
        else {
            log.info("Model answers");
        }
        return response;
    }

    @Override
    public String getName() {
        return "StepLogAdvisor";
    }

    @Override
    public int getOrder() {
        return ToolCallingAdvisor.DEFAULT_ORDER + 1;
    }
}
