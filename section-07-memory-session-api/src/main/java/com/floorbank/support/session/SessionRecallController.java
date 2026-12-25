package com.floorbank.support.session;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.ai.session.tool.SessionRecallTools;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
public class SessionRecallController {

    private final ChatClient chatClient;
    private final SessionService sessionService;

    public SessionRecallController(ChatClient.Builder builder, SessionService sessionService) {
        this.sessionService = sessionService;
        this.chatClient = builder
                .defaultSystem("""
                        You are the support assistant of Floor Bank, a bank in India. Answer in at most two sentences.
                        If the customer refers to something from earlier that you can't see, search the conversation,
                        using one or two simple keywords, such as a name or a topic.""")
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .compaction(new TurnCountTrigger(2), WindowCompactionStrategy.builder().lastTurns(1).build())
                        .sessionIdInToolContext(true)
                        .build())
                .defaultTools(SessionRecallTools.builder(sessionService).build())
                .build();
    }

    @GetMapping("/session/recall")
    public String chat(@RequestParam String session, @RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(session))
                .call()
                .content();
    }

    record Entry(String role, String text) {
    }

    @GetMapping("/session/recall/view")
    public List<Entry> view(@RequestParam String session) {
        return sessionService.getActiveMessages(session).stream()
                .map(m -> new Entry(m.getMessageType().getValue(), describe(m)))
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
