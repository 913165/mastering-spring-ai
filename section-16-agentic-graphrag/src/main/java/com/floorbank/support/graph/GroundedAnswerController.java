package com.floorbank.support.graph;

import java.util.List;
import java.util.Map;

import org.neo4j.driver.Driver;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GroundedAnswerController {

    private static final String SYSTEM = """
            You are a Floor Bank investigation assistant. Use the tools to look things up.
            List as evidence every account number, device id and policy id that your answer relies on.
            If the tools return nothing that supports an answer, return an empty evidence list.
            """;

    private final ChatClient chatClient;
    private final Driver graphDriver;

    public GroundedAnswerController(OpenAiChatModel chatModel, GraphTools graphTools, Driver graphDriver) {
        this.chatClient = ChatClient.builder(chatModel).defaultSystem(SYSTEM).defaultTools(graphTools).build();
        this.graphDriver = graphDriver;
    }

    @GetMapping("/graph/grounded/ask")
    public Grounded ask(@RequestParam String question) {
        Draft draft = chatClient.prompt().user(question).call().entity(Draft.class);
        List<String> found = graphDriver.executableQuery("""
                UNWIND $ids AS id
                MATCH (n) WHERE n.number = id OR n.id = id
                RETURN DISTINCT id""")
                .withParameters(Map.of("ids", draft.evidence())).execute().records().stream()
                .map(r -> r.get("id").asString()).toList();
        List<String> missing = draft.evidence().stream().filter(id -> !found.contains(id)).toList();
        if (found.isEmpty()) {
            return new Grounded("I can't confirm that from the graph.", found, missing, false);
        }
        return new Grounded(draft.answer(), found, missing, missing.isEmpty());
    }

    public record Draft(String answer, List<String> evidence) {}

    public record Grounded(String answer, List<String> evidence, List<String> notInGraph, boolean grounded) {}
}
