package com.floorbank.support.advisor;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;

public class KnownAnswerAdvisor implements CallAdvisor {

    private static final Logger log = LoggerFactory.getLogger(KnownAnswerAdvisor.class);

    private static final Map<String, String> ANSWERS = Map.of(
            "branch timings", "Floor Bank branches are open from 10 am to 4 pm, Monday to Saturday, except the second and fourth Saturday.",
            "cheque book", "Order a new cheque book in the Floor Bank app, under Services. It reaches your address in about five working days.",
            "customer care", "Open the Help tab in the Floor Bank app to call or chat with customer care, any time of the day.");

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        String question = request.prompt().getUserMessage().getText().toLowerCase();
        for (Map.Entry<String, String> known : ANSWERS.entrySet()) {
            if (question.contains(known.getKey())) {
                log.info("Answered from known answers: {}", known.getKey());
                ChatResponse answer = new ChatResponse(
                        List.of(new Generation(new AssistantMessage(known.getValue()))));
                return ChatClientResponse.builder()
                        .chatResponse(answer)
                        .context(request.context())
                        .build();
            }
        }
        log.info("No known answer, calling the model");
        return chain.nextCall(request);
    }

    @Override
    public String getName() {
        return "KnownAnswerAdvisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
