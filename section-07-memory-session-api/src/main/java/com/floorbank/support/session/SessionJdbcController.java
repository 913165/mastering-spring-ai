package com.floorbank.support.session;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.jdbc.JdbcSessionRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class SessionJdbcController {

    private final ChatClient chatClient;
    private final JdbcTemplate jdbcTemplate;

    public SessionJdbcController(ChatClient.Builder builder, JdbcSessionRepository repository,
                                 JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;

        SessionService sessionService = DefaultSessionService.builder()
                .sessionRepository(repository)
                .build();

        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Answer in at most two sentences.")
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .build();
    }

    @GetMapping("/session/db/chat")
    public String chat(@RequestParam String session, @RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(session))
                .call()
                .content();
    }

    @GetMapping("/session/db/rows")
    public List<Map<String, Object>> rows(@RequestParam String session) {
        return jdbcTemplate.queryForList(
                "SELECT seq, message_type, message_content FROM ai_session_event WHERE session_id = ? ORDER BY seq",
                session);
    }
}
