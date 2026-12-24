package com.floorbank.support.controller;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TemplateController {

    private final ChatClient chatClient;

    public TemplateController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/template/pending")
    public Map<String, Object> pending(@RequestParam String payment, @RequestParam int amount) {
        PromptTemplate template = PromptTemplate.builder()
                .template("A Floor Bank customer sees a {payment} of {amount} rupees as pending. "
                        + "Explain why in two sentences, in plain text.")
                .build();

        Map<String, Object> values = Map.of("payment", payment, "amount", amount);
        String text = template.render(values);

        Prompt prompt = template.create(values);
        String answer = chatClient.prompt(prompt).call().content();

        return Map.of("text", text, "answer", answer);
    }
}
