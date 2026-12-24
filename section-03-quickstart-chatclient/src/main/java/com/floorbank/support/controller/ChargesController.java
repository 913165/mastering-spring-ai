package com.floorbank.support.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChargesController {

    private final ChatClient chatClient;

    public ChargesController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/charges/explain")
    public String explain(@RequestParam String product,
                          @RequestParam String customerType,
                          @RequestParam String language) {
        return chatClient.prompt()
                .system(s -> s.text("You are a polite support agent for Floor Bank. Reply in {language}.")
                        .param("language", language))
                .user(u -> u.text("Explain the {product} charges for a {customerType} customer, in three short points.")
                        .param("product", product)
                        .param("customerType", customerType))
                .call()
                .content();
    }

    @GetMapping("/charges/json")
    public String json(@RequestParam String product) {
        return chatClient.prompt()
                .user(u -> u.text("Reply only with JSON like {\"product\": \"\", \"charges\": []} for the <product> account.")
                        .param("product", product))
                .templateRenderer(StTemplateRenderer.builder()
                        .startDelimiterToken('<')
                        .endDelimiterToken('>')
                        .build())
                .call()
                .content();
    }
}
