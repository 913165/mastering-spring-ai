package com.floorbank.support.casestudy;

import java.util.List;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;

public class ModelCallRecorder implements BaseAdvisor {

    public static final String TRACE = "deskTrace";

    @Override
    @SuppressWarnings("unchecked")
    public ChatClientRequest before(ChatClientRequest request, AdvisorChain chain) {
        List<String> trace = (List<String>) request.context().get(TRACE);
        if (trace != null) {
            trace.add("Model call: " + request.prompt().getUserMessage().getText());
            trace.add("Rules: " + request.prompt().getSystemMessage().getText());
        }
        return request;
    }

    @Override
    @SuppressWarnings("unchecked")
    public ChatClientResponse after(ChatClientResponse response, AdvisorChain chain) {
        List<String> trace = (List<String>) response.context().get(TRACE);
        if (trace != null) {
            String answer = response.chatResponse().getResult().getOutput().getText();
            trace.add("Answer: " + answer.trim().split("\\s+").length + " words");
        }
        return response;
    }

    @Override
    public int getOrder() {
        return 1000;
    }
}
