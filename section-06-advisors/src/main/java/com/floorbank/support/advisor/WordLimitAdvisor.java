package com.floorbank.support.advisor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;

public class WordLimitAdvisor implements CallAdvisor {

    private static final Logger log = LoggerFactory.getLogger(WordLimitAdvisor.class);

    private final int maxWords;
    private final int maxAttempts;

    public WordLimitAdvisor(int maxWords, int maxAttempts) {
        this.maxWords = maxWords;
        this.maxAttempts = maxAttempts;
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        String question = request.prompt().getUserMessage().getText();
        ChatClientRequest current = request;
        ChatClientResponse response = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            response = chain.copy(this).nextCall(current);
            String answer = response.chatResponse().getResult().getOutput().getText();
            int words = answer.trim().split("\\s+").length;
            log.info("Attempt {}: {} words (limit {})", attempt, words, maxWords);
            if (words <= maxWords) {
                return response;
            }
            String retry = question + "\nYour last answer had " + words
                    + " words. Answer again in at most " + maxWords + " words.";
            current = current.mutate()
                    .prompt(current.prompt().augmentUserMessage(retry))
                    .build();
        }
        return response;
    }

    @Override
    public String getName() {
        return "WordLimitAdvisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
