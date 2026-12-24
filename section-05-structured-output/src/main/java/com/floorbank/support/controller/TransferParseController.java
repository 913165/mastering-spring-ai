package com.floorbank.support.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.floorbank.support.model.TransferRequest;

@RestController
public class TransferParseController {

    private final ChatClient chatClient;

    public TransferParseController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/structured/how")
    public Map<String, Object> how(@RequestParam String message) {
        BeanOutputConverter<TransferRequest> converter = new BeanOutputConverter<>(TransferRequest.class);

        String raw = chatClient.prompt()
                .user(u -> u.text("Read this Floor Bank customer message and pull out the transfer details. {format} Message: {message}")
                        .param("format", converter.getFormat())
                        .param("message", message))
                .call()
                .content();

        TransferRequest request = converter.convert(raw);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("format", converter.getFormat());
        result.put("raw", raw);
        result.put("request", request);
        return result;
    }
}
