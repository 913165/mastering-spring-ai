package com.floorbank.support.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.floorbank.support.advisor.AccountMaskingAdvisor;
import com.floorbank.support.advisor.TraceAdvisor;

@RestController
public class OrderController {

    private final ChatClient chatClient;

    public OrderController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/advisors/order/trace")
    public String trace(@RequestParam String question) {
        return chatClient.prompt()
                .advisors(new TraceAdvisor("inner", 10), new TraceAdvisor("outer", -10))
                .user(question)
                .call()
                .content();
    }

    @GetMapping("/advisors/order/leaky")
    public String leaky(@RequestParam String question) {
        return chatClient.prompt()
                .advisors(new AccountMaskingAdvisor(), new SimpleLoggerAdvisor(-1))
                .user(question)
                .call()
                .content();
    }

    @GetMapping("/advisors/order/safe")
    public String safe(@RequestParam String question) {
        return chatClient.prompt()
                .advisors(new AccountMaskingAdvisor(), new SimpleLoggerAdvisor(1))
                .user(question)
                .call()
                .content();
    }
}
