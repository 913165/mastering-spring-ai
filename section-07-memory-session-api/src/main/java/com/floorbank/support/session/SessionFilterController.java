package com.floorbank.support.session;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.MessageFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.regex.Pattern;

@RestController
public class SessionFilterController {

    private static final Pattern CARD_NUMBER = Pattern.compile("\\b\\d{4}[ -]?\\d{4}[ -]?\\d{4}[ -]?\\d{4}\\b");

    private final ChatClient chatClient;

    public SessionFilterController(ChatClient.Builder builder, SessionService sessionService) {
        MessageFilter noCardNumbers = message ->
                message.getText() == null || !CARD_NUMBER.matcher(message.getText()).find();

        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .memory(memory -> memory
                                .eventFilter(EventFilter.lastN(20))
                                .messageFilter(noCardNumbers.and(MessageFilter.skipEmptyMessages())))
                        .build())
                .build();
    }

    @GetMapping("/session/filter")
    public String chat(@RequestParam String session, @RequestParam String message,
                       @RequestParam(required = false) Integer window) {
        ChatClient.ChatClientRequestSpec request = chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(session));
        if (window != null) {
            request = request.advisors(a -> a.param(SessionMemoryAdvisor.EVENT_FILTER_CONTEXT_KEY, EventFilter.lastN(window)));
        }
        return request.call().content();
    }
}
