package com.floorbank.support.session;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SessionChatController {

    private final ChatClient chatClient;
    private final SessionService sessionService;

    public SessionChatController(ChatClient.Builder builder, SessionService sessionService) {
        this.sessionService = sessionService;
        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .build();
    }

    @GetMapping("/session/chat")
    public String chat(@RequestParam String session, @RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(session))
                .call()
                .content();
    }

    record Line(String role, String text) {
    }

    @GetMapping("/session/history")
    public List<Line> history(@RequestParam String session) {
        return sessionService.getActiveMessages(session).stream()
                .map(m -> new Line(m.getMessageType().getValue(), m.getText()))
                .toList();
    }
}
