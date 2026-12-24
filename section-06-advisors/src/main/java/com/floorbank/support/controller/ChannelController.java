package com.floorbank.support.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.floorbank.support.advisor.ChannelAdvisor;

@RestController
public class ChannelController {

    private final ChatClient chatClient;

    public ChannelController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India.")
                .defaultAdvisors(new ChannelAdvisor())
                .build();
    }

    @GetMapping("/advisors/channel")
    public String answer(@RequestParam String question, @RequestParam String channel) {
        return chatClient.prompt()
                .user(question)
                .advisors(a -> a.param(ChannelAdvisor.CHANNEL, channel))
                .call()
                .content();
    }
}
