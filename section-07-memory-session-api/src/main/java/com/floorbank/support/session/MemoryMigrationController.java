package com.floorbank.support.session;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.MemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@SuppressWarnings("removal")
public class MemoryMigrationController {

    private static final String SYSTEM = "You are the support assistant of Floor Bank, a bank in India. Answer in at most two sentences.";

    private final ChatMemory chatMemory;
    private final SessionService sessionService;
    private final ChatClient chatMemoryClient;
    private final ChatClient sessionClient;

    public MemoryMigrationController(ChatClient.Builder builder, SessionService sessionService) {
        this.sessionService = sessionService;
        this.chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(20)
                .build();

        // Before: Chat Memory, deprecated in Spring AI 2.1
        this.chatMemoryClient = builder.clone()
                .defaultSystem(SYSTEM)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();

        // After: Session Memory
        this.sessionClient = builder.clone()
                .defaultSystem(SYSTEM)
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .build();
    }

    @GetMapping("/migrate/chat-memory")
    public String withChatMemory(@RequestParam String conversation, @RequestParam String message) {
        return ask(chatMemoryClient, conversation, message);
    }

    @GetMapping("/migrate/session")
    public String withSession(@RequestParam String conversation, @RequestParam String message) {
        return ask(sessionClient, conversation, message);
    }

    private String ask(ChatClient client, String conversation, String message) {
        return client.prompt()
                .user(message)
                .advisors(a -> a.param(MemoryAdvisor.CONVERSATION_ID, conversation))
                .call()
                .content();
    }

    record Stored(List<String> chatMemory, List<String> session) {
    }

    @GetMapping("/migrate/stored")
    public Stored stored(@RequestParam String conversation) {
        return new Stored(
                lines(chatMemory.get(conversation)),
                lines(sessionService.getActiveMessages(conversation)));
    }

    private List<String> lines(List<Message> messages) {
        return messages.stream()
                .map(m -> m.getMessageType().getValue() + ": " + m.getText())
                .toList();
    }
}
