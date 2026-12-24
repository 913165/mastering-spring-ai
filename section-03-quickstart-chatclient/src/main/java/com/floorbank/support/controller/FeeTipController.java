package com.floorbank.support.controller;

import java.util.List;

import com.floorbank.support.model.FeeTip;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class FeeTipController {

    private final ChatClient chatClient;

    public FeeTipController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/support/fee-tips")
    public Mono<List<FeeTip>> feeTips(@RequestParam int count) {
        var converter = new BeanOutputConverter<>(new ParameterizedTypeReference<List<FeeTip>>() {});

        return chatClient.prompt()
                .user(u -> u.text("List {count} common savings account fees at Floor Bank, and how to avoid each one. {format}")
                        .param("count", count)
                        .param("format", converter.getFormat()))
                .stream()
                .content()
                .collectList()
                .map(parts -> converter.convert(String.join("", parts)));
    }
}
