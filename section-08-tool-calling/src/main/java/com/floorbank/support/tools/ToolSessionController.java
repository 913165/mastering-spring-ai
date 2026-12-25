package com.floorbank.support.tools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
public class ToolSessionController {

    public record Entry(String role, String text) {
    }

    private final ChatClient chatClient;
    private final SessionService sessionService;

    public ToolSessionController(ChatClient.Builder builder, SessionService sessionService) {
        this.sessionService = sessionService;
        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .sessionIdInToolContext(true)
                        .build())
                .defaultTools(new RewardTools(sessionService))
                .build();
    }

    @GetMapping("/tools/session/open")
    public String open(@RequestParam String session, @RequestParam String customer) {
        sessionService.create(CreateSessionRequest.builder()
                .id(session)
                .metadata("customer", customer)
                .build());
        return "Session " + session + " opened for " + customer;
    }

    @GetMapping("/tools/session/chat")
    public String chat(@RequestParam String session, @RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(session))
                .call()
                .content();
    }

    @GetMapping("/tools/session/log")
    public List<Entry> log(@RequestParam String session) {
        return sessionService.getActiveMessages(session).stream()
                .map(message -> new Entry(message.getMessageType().getValue(), describe(message)))
                .toList();
    }

    private String describe(Message message) {
        if (message instanceof AssistantMessage assistant && assistant.hasToolCalls()) {
            return assistant.getToolCalls().stream()
                    .map(call -> "calls " + call.name() + " " + call.arguments())
                    .collect(Collectors.joining("; "));
        }
        if (message instanceof ToolResponseMessage toolResponse) {
            return toolResponse.getResponses().stream()
                    .map(ToolResponseMessage.ToolResponse::responseData)
                    .collect(Collectors.joining("; "));
        }
        return message.getText();
    }
}
