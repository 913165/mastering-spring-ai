package com.floorbank.support.casestudy;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.MessageFilter;
import org.springframework.ai.session.Session;
import org.springframework.ai.session.SessionEvent;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.ChatModelSummarizer;
import org.springframework.ai.session.compaction.CompactionStrategy;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.ai.session.jdbc.JdbcSessionRepository;
import org.springframework.ai.session.tool.SessionRecallTools;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/case-study/helpdesk")
public class HelpDeskController {

    private static final Pattern CARD_NUMBER = Pattern.compile("\\b\\d{4}[ -]?\\d{4}[ -]?\\d{4}[ -]?\\d{4}\\b");

    private final SessionService sessionService;
    private final ChatClient chatClient;

    public HelpDeskController(ChatClient.Builder builder, OpenAiChatModel chatModel,
                              JdbcSessionRepository repository) {
        this.sessionService = DefaultSessionService.builder()
                .sessionRepository(repository)
                .build();

        MessageFilter noCardNumbers = message ->
                message.getText() == null || !CARD_NUMBER.matcher(message.getText()).find();

        CompactionStrategy strategy = WindowCompactionStrategy.builder()
                .lastTurns(2)
                .summarizer(ChatModelSummarizer.builder(chatModel).build())
                .build();

        this.chatClient = builder
                .defaultSystem("""
                        You are the help desk of Floor Bank, a bank in India. Answer in at most two sentences, in {language}.
                        If the customer refers to something from earlier that you can't see, search the conversation,
                        using one or two simple keywords.""")
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .compaction(new TurnCountTrigger(3), strategy)
                        .sessionIdInToolContext(true)
                        .memory(memory -> memory
                                .messageFilter(noCardNumbers.and(MessageFilter.skipEmptyMessages())))
                        .build())
                .defaultTools(SessionRecallTools.builder(sessionService).build())
                .build();
    }

    @GetMapping("/open")
    public String open(@RequestParam String session, @RequestParam String language) {
        sessionService.findOrCreate(CreateSessionRequest.builder()
                .id(session)
                .metadata("language", language)
                .build());
        return "Session " + session + " is open, in " + language;
    }

    record Reply(String answer, int eventsInLog, int messagesInView, boolean summarized) {
    }

    @GetMapping("/ask")
    public Reply ask(@RequestParam String session, @RequestParam String message) {
        Session found = sessionService.findById(session);
        String answer = chatClient.prompt()
                .system(s -> s.param("language", found.metadata().get("language")))
                .user(message)
                .advisors(SessionAdvisors.session(session))
                .call()
                .content();

        List<SessionEvent> view = sessionService.getEvents(session, EventFilter.active());
        return new Reply(
                answer,
                sessionService.getEvents(session).size(),
                view.size(),
                view.stream().anyMatch(SessionEvent::isSynthetic));
    }
}
