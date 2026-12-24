package com.floorbank.support.controller;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.MapOutputConverter;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SortController {

    private final ChatClient chatClient;

    public SortController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/template/sort")
    public Map<String, Object> sort(@RequestParam String message) {
        PromptTemplate template = PromptTemplate.builder()
                .renderer(StTemplateRenderer.builder()
                        .startDelimiterToken('<')
                        .endDelimiterToken('>')
                        .build())
                .template("""
                        Read this message from a customer of Floor Bank, a bank in India, and sort it.
                        Reply with JSON only, in this shape:
                        {"category": "cards, payments, loans or accounts", "urgent": true or false}
                        Message: <message>
                        """)
                .build();

        String reply = chatClient.prompt(template.create(Map.of("message", message))).call().content();
        Map<String, Object> result = new MapOutputConverter().convert(reply);

        return Map.of("message", message, "result", result);
    }
}
