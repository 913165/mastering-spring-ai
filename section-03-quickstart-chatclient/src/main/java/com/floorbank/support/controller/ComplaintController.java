package com.floorbank.support.controller;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ComplaintController {

    private final ChatClient chatClient;

    public ComplaintController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/complaints/reply")
    public Map<String, Object> reply(@RequestParam String ticketId,
                                     @RequestParam String complaint) {
        ChatClientResponse response = chatClient.prompt()
                .user(u -> u.text("Reply to this Floor Bank customer in two sentences: {complaint}")
                        .param("complaint", complaint))
                .advisors(a -> a.param("ticketId", ticketId)
                        .param("channel", "web"))
                .call()
                .chatClientResponse();

        return Map.of(
                "ticketId", String.valueOf(response.context().get("ticketId")),
                "channel", String.valueOf(response.context().get("channel")),
                "contextKeys", response.context().keySet(),
                "answer", response.chatResponse().getResult().getOutput().getText());
    }
}
