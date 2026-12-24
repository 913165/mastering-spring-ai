package com.floorbank.support.advisor;

import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;

public class AccountMaskingAdvisor implements BaseAdvisor {

    private static final Logger log = LoggerFactory.getLogger(AccountMaskingAdvisor.class);

    private static final Pattern ACCOUNT_NUMBER = Pattern.compile("\\b\\d{9,18}\\b");

    @Override
    public ChatClientRequest before(ChatClientRequest request, AdvisorChain chain) {
        String text = request.prompt().getUserMessage().getText();
        String masked = ACCOUNT_NUMBER.matcher(text)
                .replaceAll(m -> "XXXX" + m.group().substring(m.group().length() - 4));
        if (masked.equals(text)) {
            return request;
        }
        log.info("Masked user message: {}", masked);
        return request.mutate()
                .prompt(request.prompt().augmentUserMessage(masked))
                .build();
    }

    @Override
    public ChatClientResponse after(ChatClientResponse response, AdvisorChain chain) {
        return response;
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
