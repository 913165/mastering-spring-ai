package com.floorbank.support.controller;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DeclinedController {

    private final ChatClient chatClient;

    public DeclinedController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/template/declined")
    public Map<String, Object> declined(@RequestParam String segment,
                                        @RequestParam String product,
                                        @RequestParam String merchant) {
        SystemPromptTemplate systemTemplate = new SystemPromptTemplate(
                "You are the assistant of Floor Bank, a bank in India, for {segment} customers. "
                + "Answer in {sentences} short sentences, in plain text.");
        Message systemMessage = systemTemplate.createMessage(Map.of("segment", segment, "sentences", 3));

        PromptTemplate userTemplate = new PromptTemplate(
                "My {product} was declined at {merchant}. What should I check?");
        Message userMessage = userTemplate.createMessage(Map.of("product", product, "merchant", merchant));

        Prompt prompt = new Prompt(List.of(systemMessage, userMessage));
        String answer = chatClient.prompt(prompt).call().content();

        return Map.of("system", systemMessage.getText(), "user", userMessage.getText(), "answer", answer);
    }
}
