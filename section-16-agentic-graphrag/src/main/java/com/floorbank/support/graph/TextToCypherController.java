package com.floorbank.support.graph;

import java.util.List;
import java.util.Map;
import java.time.Duration;
import java.util.regex.Pattern;

import org.neo4j.driver.Driver;
import org.neo4j.driver.TransactionConfig;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TextToCypherController {

    static final String SCHEMA = """
            Nodes: (:Customer {id, name, city}), (:Account {number, status, opened}), (:Device {id, model}),
                   (:Merchant {name, category}), (:Branch {code, name, city}), (:Product {name, type, dailyTransferLimit})
            Relationships: (Customer)-[:OWNS]->(Account), (Customer)-[:USED]->(Device),
                   (Account)-[:OF_PRODUCT]->(Product), (Account)-[:HELD_AT]->(Branch),
                   (Account)-[:PAID {amount, on}]->(Merchant), (Account)-[:TRANSFERRED {amount, at}]->(Account)
            Account status is ACTIVE or FROZEN.
            """;

    private static final String SYSTEM = """
            Write one read-only Cypher query for Neo4j 5 that answers the question, using only this schema:
            """ + SCHEMA + """
            Return readable columns, not whole nodes. Never write, change or delete data.
            """;

    private static final Pattern WRITES = Pattern.compile(
            "\\b(CREATE|MERGE|DELETE|DETACH|SET|REMOVE|DROP|LOAD|FOREACH|CALL)\\b", Pattern.CASE_INSENSITIVE);

    private final ChatClient chatClient;
    private final Driver graphDriver;

    public TextToCypherController(OpenAiChatModel chatModel, Driver graphDriver) {
        this.chatClient = ChatClient.create(chatModel);
        this.graphDriver = graphDriver;
    }

    @GetMapping("/graph/cypher/ask")
    public Result ask(@RequestParam String question) {
        GeneratedQuery query = chatClient.prompt().system(SYSTEM).user(question).call().entity(GeneratedQuery.class);
        return run(query.cypher());
    }

    @GetMapping("/graph/cypher/run")
    public Result run(@RequestParam String cypher) {
        if (WRITES.matcher(cypher).find()) {
            return new Result(cypher, "refused: the query tries to change the graph", List.of());
        }
        String limited = cypher.strip().replaceAll(";$", "");
        if (!limited.toUpperCase().contains("LIMIT")) {
            limited = limited + " LIMIT 25";
        }
        String finalCypher = limited;
        try (var session = graphDriver.session()) {
            List<Map<String, Object>> rows = session.executeRead(
                    tx -> tx.run(finalCypher).list(r -> r.asMap()),
                    TransactionConfig.builder().withTimeout(Duration.ofSeconds(3)).build());
            return new Result(finalCypher, "ok", rows);
        } catch (Exception e) {
            return new Result(finalCypher, "failed: " + e.getMessage(), List.of());
        }
    }

    public record GeneratedQuery(String cypher) {}

    public record Result(String cypher, String status, List<Map<String, Object>> rows) {}
}
