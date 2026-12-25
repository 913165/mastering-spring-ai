package com.floorbank.support.session;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.ChatModelSummarizer;
import org.springframework.ai.session.compaction.CompactionStrategy;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SessionCompactionController {

    private final ChatClient chatClient;
    private final SessionService sessionService;

    public SessionCompactionController(ChatClient.Builder builder, OpenAiChatModel chatModel,
                                       SessionService sessionService) {
        this.sessionService = sessionService;

        CompactionStrategy strategy = WindowCompactionStrategy.builder()
                .lastTurns(2)
                .summarizer(ChatModelSummarizer.builder(chatModel).build())
                .build();

        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Answer in at most two sentences.")
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .compaction(new TurnCountTrigger(3), strategy)
                        .build())
                .build();
    }

    @GetMapping("/session/compact")
    public String chat(@RequestParam String session, @RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(session))
                .call()
                .content();
    }

    record Entry(String role, boolean synthetic, String text) {
    }

    record LogView(int eventsInLog, int messagesInView, List<Entry> view) {
    }

    @GetMapping("/session/compact/log")
    public LogView log(@RequestParam String session) {
        int eventsInLog = sessionService.getEvents(session, EventFilter.all()).size();
        List<Entry> view = sessionService.getEvents(session, EventFilter.active()).stream()
                .map(e -> new Entry(e.getMessageType().getValue(), e.isSynthetic(), e.getMessage().getText()))
                .toList();
        return new LogView(eventsInLog, view.size(), view);
    }
}
