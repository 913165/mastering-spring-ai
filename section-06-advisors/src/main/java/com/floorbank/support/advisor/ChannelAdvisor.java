package com.floorbank.support.advisor;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.messages.SystemMessage;

public class ChannelAdvisor implements BaseAdvisor {

    public static final String CHANNEL = "channel";

    private static final Logger log = LoggerFactory.getLogger(ChannelAdvisor.class);

    private static final Map<String, String> RULES = Map.of(
            "sms", "Reply in plain text, in under 160 characters. No markdown.",
            "app", "Reply in at most three short bullet points.",
            "branch", "Reply formally, so a branch officer can read it out to the customer.");

    @Override
    public ChatClientRequest before(ChatClientRequest request, AdvisorChain chain) {
        String channel = (String) request.context().getOrDefault(CHANNEL, "app");
        String rule = RULES.getOrDefault(channel, RULES.get("app"));
        return request.mutate()
                .prompt(request.prompt().augmentSystemMessage(
                        system -> new SystemMessage(system.getText() + "\n" + rule)))
                .build();
    }

    @Override
    public ChatClientResponse after(ChatClientResponse response, AdvisorChain chain) {
        String channel = (String) response.context().getOrDefault(CHANNEL, "app");
        String reply = response.chatResponse().getResult().getOutput().getText();
        log.info("channel={} reply={} characters", channel, reply.length());
        return response;
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
