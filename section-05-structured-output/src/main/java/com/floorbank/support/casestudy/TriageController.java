package com.floorbank.support.casestudy;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.ai.chat.client.AdvisorParams;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tools.jackson.core.JacksonException;

@RestController
@RequestMapping("/case-study/triage")
public class TriageController {

    private final ChatClient chatClient;

    public TriageController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You help the support desk of Floor Bank, a bank in India. "
                        + "Read the customer email and fill in the ticket. "
                        + "If the date of a charge is not given, write unknown.")
                .defaultAdvisors(AdvisorParams.ENABLE_NATIVE_STRUCTURED_OUTPUT)
                .build();
    }

    @PostMapping
    public Map<String, Object> triage(@RequestBody String email) {
        Map<String, Object> out = new LinkedHashMap<>();
        try {
            ResponseEntity<ChatResponse, Ticket> result = chatClient.prompt()
                    .user(u -> u.text("Customer email: {email}").param("email", email))
                    .call()
                    .responseEntity(Ticket.class, spec -> spec.validateSchema());
            out.put("ticket", result.entity());
            out.put("totalTokens", result.response().getMetadata().getUsage().getTotalTokens());
        } catch (JacksonException e) {
            out.put("error", "The email is missing some details. Please read it yourself.");
        }
        return out;
    }
}
