package com.floorbank.support.casestudy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/case-study")
public class ComplaintDeskController {

    private final ChatClient triageClient;
    private final ChatClient replyClient;

    public ComplaintDeskController(ChatClient.Builder builder) {
        this.triageClient = builder.clone()
                .defaultSystem("""
                        You triage Floor Bank customer complaints.
                        Category is one of CARD, UPI, LOAN, ACCOUNT or OTHER.
                        Urgency is LOW, MEDIUM or HIGH. Summary is one short sentence.""")
                .defaultOptions(OpenAiChatOptions.builder().model("gpt-5.4-mini"))
                .build();

        this.replyClient = builder.clone()
                .defaultSystem("""
                        You are a Floor Bank support agent. Reply to the customer in three short
                        sentences, in plain text. Never ask for a PIN, OTP, password or card number.""")
                .defaultOptions(OpenAiChatOptions.builder().model("gpt-5.4").streamUsage(true))
                .build();
    }

    @GetMapping("/triage")
    public Map<String, Object> triage(@RequestParam String message) {
        ResponseEntity<ChatResponse, Complaint> result = triageClient.prompt()
                .user(message)
                .call()
                .responseEntity(Complaint.class);
        ChatResponseMetadata metadata = result.response().getMetadata();
        return Map.of(
                "complaint", result.entity(),
                "model", metadata.getModel(),
                "tokens", metadata.getUsage().getTotalTokens());
    }

    @GetMapping(value = "/reply", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Map<String, Object>>> reply(@RequestParam String message,
                                                            @RequestParam String category) {
        return replyClient.prompt()
                .user(u -> u.text("Category: {category}\nComplaint: {message}")
                        .param("category", category)
                        .param("message", message))
                .stream()
                .chatResponse()
                .flatMapIterable(this::toEvents)
                .concatWithValues(event("done", Map.of()));
    }

    private List<ServerSentEvent<Map<String, Object>>> toEvents(ChatResponse response) {
        List<ServerSentEvent<Map<String, Object>>> events = new ArrayList<>();
        if (response.getResult() != null && response.getResult().getOutput().getText() != null) {
            events.add(event("text", Map.of("text", response.getResult().getOutput().getText())));
        }
        Usage usage = response.getMetadata().getUsage();
        if (usage != null && usage.getTotalTokens() != null && usage.getTotalTokens() > 0) {
            events.add(event("usage", Map.of(
                    "model", response.getMetadata().getModel(),
                    "tokens", usage.getTotalTokens())));
        }
        return events;
    }

    private ServerSentEvent<Map<String, Object>> event(String name, Map<String, Object> data) {
        return ServerSentEvent.builder(data).event(name).build();
    }
}
