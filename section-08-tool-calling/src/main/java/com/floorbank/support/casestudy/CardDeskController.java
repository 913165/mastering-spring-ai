package com.floorbank.support.casestudy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallDecision;
import org.springframework.ai.model.tool.ToolCallDecisions;
import org.springframework.ai.model.tool.ToolCallLimitBehavior;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.execution.ToolExecutionExceptionProcessor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/case-study/cards")
public class CardDeskController {

    private static final Logger log = LoggerFactory.getLogger(CardDeskController.class);

    public record PendingCall(String tool, String arguments) {
    }

    public record Reply(String status, String text, List<PendingCall> waitingForApproval) {
    }

    private final SessionService sessionService;
    private final CardDeskTools cardTools;
    private final ToolCallingManager toolCallingManager;
    private final ChatClient chatClient;
    private final Map<String, ChatResponse> pausedReplies = new ConcurrentHashMap<>();

    public CardDeskController(ChatClient.Builder builder, SessionService sessionService) {
        this.sessionService = sessionService;
        this.cardTools = new CardDeskTools(sessionService);

        ToolExecutionExceptionProcessor safeErrors = exception -> {
            log.warn("Tool {} failed: {}", exception.getToolDefinition().name(), exception.getMessage());
            return exception.getCause() instanceof IllegalArgumentException
                    ? exception.getMessage()
                    : "The card system is not available right now. Ask the customer to try again later.";
        };
        this.toolCallingManager = ToolCallingManager.builder()
                .toolExecutionExceptionProcessor(safeErrors)
                .maxCallsPerTool(5)
                .maxTotalToolCalls(10)
                .onLimitExceeded(ToolCallLimitBehavior.RETURN_ERROR_RESPONSE)
                .build();

        this.chatClient = builder
                .defaultSystem("""
                        You are the card services assistant of Floor Bank, a bank in India. Keep answers short.
                        Use the tools to look up and block the customer's cards.""")
                .defaultAdvisors(ToolCallingAdvisor.builder().toolCallingManager(toolCallingManager).build())
                .defaultAdvisors(SessionAdvisors.builder(sessionService).sessionIdInToolContext(true).build())
                .defaultTools(cardTools)
                .build();
    }

    @GetMapping("/open")
    public String open(@RequestParam String session, @RequestParam String customer) {
        sessionService.findOrCreate(CreateSessionRequest.builder()
                .id(session)
                .metadata("customer", customer)
                .build());
        return "Session " + session + " is open for " + customer;
    }

    @GetMapping("/ask")
    public Reply ask(@RequestParam String session, @RequestParam String message) {
        ChatResponse response = chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(session))
                .call()
                .chatResponse();
        return reply(session, response);
    }

    @GetMapping("/decide")
    public Reply decide(@RequestParam String session, @RequestParam boolean approve) {
        ChatResponse paused = pausedReplies.remove(session);
        AssistantMessage pausedReply = paused.getResult().getOutput();
        List<String> waiting = ToolCallDecisions.awaitingDecision(paused);
        List<ToolCallDecision> decisions = ToolCallDecisions.toolCallKeys(pausedReply).stream()
                .map(key -> !waiting.contains(key) || approve
                        ? ToolCallDecision.allow(key)
                        : ToolCallDecision.deny(key, "The customer did not approve this."))
                .toList();

        // The session already holds the paused reply: run its calls on the history before it
        List<Message> history = new ArrayList<>(sessionService.getActiveMessages(session));
        history.remove(history.size() - 1);
        Prompt prompt = new Prompt(history, ToolCallingChatOptions.builder()
                .toolCallbacks(ToolCallbacks.from(cardTools))
                .toolContext(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY, session)
                .build());
        ToolExecutionResult result = toolCallingManager.executeToolCalls(prompt, paused,
                new ToolCallDecisions(decisions));

        // Send the paused reply and the tool results: the session stores the results, then the answer
        List<Message> turn = result.conversationHistory();
        ChatResponse response = chatClient.prompt()
                .messages(turn.subList(turn.size() - 2, turn.size()))
                .advisors(SessionAdvisors.session(session))
                .call()
                .chatResponse();
        return reply(session, response);
    }

    private Reply reply(String session, ChatResponse response) {
        if (!ToolCallDecisions.isAwaitingDecision(response)) {
            return new Reply("DONE", response.getResult().getOutput().getText(), List.of());
        }
        pausedReplies.put(session, response);
        List<PendingCall> calls = response.getResult().getOutput().getToolCalls().stream()
                .map(call -> new PendingCall(call.name(), call.arguments()))
                .toList();
        return new Reply("WAITING_FOR_APPROVAL", null, calls);
    }
}
