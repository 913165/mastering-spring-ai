package com.floorbank.support.session;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.Session;
import org.springframework.ai.session.SessionAttributes;
import org.springframework.ai.session.SessionEvent;
import org.springframework.ai.session.SessionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class SessionBasicsController {

    private final SessionService sessionService;

    public SessionBasicsController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    record EventView(String type, String role, String text, boolean turnStart) {
    }

    record SessionView(String sessionId, Map<String, Object> metadata, List<EventView> events) {
    }

    @GetMapping("/session/basics")
    public SessionView basics(@RequestParam String customer) {
        Session session = sessionService.create(CreateSessionRequest.builder()
                .metadata(SessionAttributes.PRINCIPAL_NAME, customer)
                .build());

        sessionService.appendMessage(session.id(), new UserMessage("What is the instalment on my home loan?"));
        sessionService.appendMessage(session.id(), new AssistantMessage("Your instalment is 18,450 rupees, due on the 5th of every month."));
        sessionService.appendMessage(session.id(), new UserMessage("Can I pay it early this month?"));

        List<EventView> events = sessionService.getEvents(session.id()).stream()
                .map(this::describe)
                .toList();

        return new SessionView(session.id(), session.metadata(), events);
    }

    private EventView describe(SessionEvent event) {
        return new EventView(
                event.getType().name(),
                event.getMessageType().name(),
                event.getMessage().getText(),
                event.isTurnStart());
    }
}
