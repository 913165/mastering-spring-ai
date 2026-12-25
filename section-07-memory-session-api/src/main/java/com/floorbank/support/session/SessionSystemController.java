package com.floorbank.support.session;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.Session;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SessionSystemController {

    private final SessionService sessionService = DefaultSessionService.builder()
            .sessionRepository(InMemorySessionRepository.builder().build())
            .allowSystemMessages(true)
            .build();

    private final ChatClient chatClient;

    public SessionSystemController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Answer in at most two sentences, in {language}.")
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .build();
    }

    @GetMapping("/session/system/open")
    public String open(@RequestParam String session, @RequestParam String language) {
        sessionService.create(CreateSessionRequest.builder()
                .id(session)
                .metadata("language", language)
                .build());
        return "Opened session " + session + " in " + language;
    }

    @GetMapping("/session/system/rule")
    public String rule(@RequestParam String session, @RequestParam String rule) {
        sessionService.appendMessage(session, new SystemMessage(rule));
        return "Stored rule for " + session + ": " + rule;
    }

    @GetMapping("/session/system/chat")
    public String chat(@RequestParam String session, @RequestParam String message) {
        Session found = sessionService.findById(session);
        return chatClient.prompt()
                .system(s -> s.param("language", found.metadata().get("language")))
                .user(message)
                .advisors(SessionAdvisors.session(session))
                .call()
                .content();
    }
}
