package com.floorbank.support.graph;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GraphAgentController {

    private static final String SYSTEM = """
            You are a Floor Bank investigation assistant. Use the tools to look things up.
            Use searchPolicies for rules, deviceLinks and moneyTrail for connections between accounts,
            and queryGraph for anything else in the graph. All amounts are in rupees.
            Answer in at most four sentences.
            """;

    private final ChatClient chatClient;

    public GraphAgentController(OpenAiChatModel chatModel, GraphTools graphTools) {
        this.chatClient = ChatClient.builder(chatModel).defaultSystem(SYSTEM).defaultTools(graphTools).build();
    }

    @GetMapping("/graph/agent/ask")
    public Answer ask(@RequestParam String question) {
        long start = System.currentTimeMillis();
        String reply = chatClient.prompt().user(question).call().content();
        return new Answer(reply, System.currentTimeMillis() - start);
    }

    public record Answer(String reply, long millis) {}
}
