package com.floorbank.support.controller;

import com.floorbank.support.model.DisputeTicket;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DisputeController {

    private final ChatClient chatClient;

    public DisputeController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/disputes/triage")
    public DisputeTicket triage(@RequestParam String complaint) {
        return chatClient.prompt()
                .user(u -> u.text("Triage this card dispute for Floor Bank. Priority is 1 (urgent) to 3 (low): {complaint}")
                        .param("complaint", complaint))
                .call()
                .entity(DisputeTicket.class, spec -> spec
                        .useProviderStructuredOutput()
                        .validateSchema());
    }
}
