package com.floorbank.support.tools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallDecision;
import org.springframework.ai.model.tool.ToolCallDecisions;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
public class HumanInTheLoopController {

    public record PendingCall(String tool, String arguments) {
    }

    public record Reply(String status, String text, String requestId, List<PendingCall> waitingForApproval) {
    }

    record PausedTurn(List<Message> history, ChatResponse response) {
    }

    private static final String SYSTEM = "You are the support assistant of Floor Bank, a bank in India. Keep answers short.";

    private final ChatClient chatClient;
    private final TransferTools transferTools = new TransferTools();
    private final ToolCallingManager toolCallingManager = ToolCallingManager.builder().build();
    private final Map<String, PausedTurn> pausedTurns = new ConcurrentHashMap<>();

    public HumanInTheLoopController(ChatClient.Builder builder) {
        this.chatClient = builder.defaultTools(transferTools).build();
    }

    @GetMapping("/tools/transfer")
    public Reply transfer(@RequestParam String message) {
        List<Message> history = List.of(new SystemMessage(SYSTEM), new UserMessage(message));
        ChatResponse response = chatClient.prompt().messages(history).call().chatResponse();
        if (!ToolCallDecisions.isAwaitingDecision(response)) {
            return new Reply("DONE", response.getResult().getOutput().getText(), null, null);
        }
        // Keep the paused turn on the server: the client only gets an id for it
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        pausedTurns.put(requestId, new PausedTurn(history, response));
        List<PendingCall> calls = response.getResult().getOutput().getToolCalls().stream()
                .map(call -> new PendingCall(call.name(), call.arguments()))
                .toList();
        return new Reply("WAITING_FOR_APPROVAL", null, requestId, calls);
    }

    @GetMapping("/tools/transfer/decide")
    public Reply decide(@RequestParam String requestId, @RequestParam boolean approve) {
        PausedTurn turn = pausedTurns.remove(requestId);
        if (turn == null) {
            return new Reply("NOT_FOUND", "No transfer is waiting for approval with id " + requestId + ".", requestId, null);
        }
        AssistantMessage paused = turn.response().getResult().getOutput();
        List<String> waiting = ToolCallDecisions.awaitingDecision(turn.response());
        List<ToolCallDecision> decisions = ToolCallDecisions.toolCallKeys(paused).stream()
                .map(key -> !waiting.contains(key) || approve
                        ? ToolCallDecision.allow(key)
                        : ToolCallDecision.deny(key, "The customer did not approve this transfer."))
                .toList();

        Prompt prompt = new Prompt(turn.history(),
                ToolCallingChatOptions.builder().toolCallbacks(ToolCallbacks.from(transferTools)).build());
        ToolExecutionResult result = toolCallingManager.executeToolCalls(prompt, turn.response(),
                new ToolCallDecisions(decisions));

        String answer = chatClient.prompt().messages(result.conversationHistory()).call().content();
        return new Reply("DONE", answer, requestId, null);
    }
}
