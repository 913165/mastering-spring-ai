package com.floorbank.support.graph;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.neo4j.driver.Driver;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GraphExtractionController {

    private static final String SYSTEM = """
            Extract facts for the Floor Bank graph from a customer complaint.
            Entity labels: Customer (key = full name), Account (key = account number),
            Device (key = phone or device model), Merchant (key = merchant name).
            Link types: OWNS (Customer to Account), USED (Customer to Device), PAID (Account to Merchant).
            Only extract what the text states. Do not guess account numbers.
            """;

    private static final Set<String> LABELS = Set.of("Customer", "Account", "Device", "Merchant");
    private static final Map<String, String> KEYS = Map.of(
            "Customer", "name", "Account", "number", "Device", "model", "Merchant", "name");
    private static final Set<String> LINKS = Set.of("OWNS", "USED", "PAID");

    private final ChatClient chatClient;
    private final Driver graphDriver;

    public GraphExtractionController(OpenAiChatModel chatModel, Driver graphDriver) {
        this.chatClient = ChatClient.create(chatModel);
        this.graphDriver = graphDriver;
    }

    @GetMapping("/graph/extract")
    public Result extract(@RequestParam String text) {
        GraphFacts facts = chatClient.prompt().system(SYSTEM).user(text).call().entity(GraphFacts.class);

        String complaintId = "CMP-" + UUID.randomUUID().toString().substring(0, 8);
        graphDriver.executableQuery("CREATE (:Complaint {id: $id, text: $text, received: datetime()})")
                .withParameters(Map.of("id", complaintId, "text", text)).execute();

        int entities = 0;
        for (Entity e : facts.entities()) {
            if (!LABELS.contains(e.label())) {
                continue;
            }
            graphDriver.executableQuery("""
                    MERGE (n:%s {%s: $key})
                    WITH n MATCH (c:Complaint {id: $id}) MERGE (c)-[:MENTIONS]->(n)""".formatted(e.label(), KEYS.get(e.label())))
                    .withParameters(Map.of("key", e.key(), "id", complaintId)).execute();
            entities++;
        }
        int links = 0;
        for (Link l : facts.links()) {
            Entity from = find(facts, l.fromKey());
            Entity to = find(facts, l.toKey());
            if (from == null || to == null || !LINKS.contains(l.type())
                    || !LABELS.contains(from.label()) || !LABELS.contains(to.label())) {
                continue;
            }
            graphDriver.executableQuery("""
                    MATCH (a:%s {%s: $from}), (b:%s {%s: $to})
                    MERGE (a)-[:%s {source: $id}]->(b)""".formatted(from.label(), KEYS.get(from.label()),
                    to.label(), KEYS.get(to.label()), l.type()))
                    .withParameters(Map.of("from", from.key(), "to", to.key(), "id", complaintId)).execute();
            links++;
        }
        return new Result(complaintId, facts, entities, links);
    }

    private static Entity find(GraphFacts facts, String key) {
        return facts.entities().stream().filter(e -> e.key().equals(key)).findFirst().orElse(null);
    }

    public record Entity(String label, String key) {}

    public record Link(String fromKey, String type, String toKey) {}

    public record GraphFacts(List<Entity> entities, List<Link> links) {}

    public record Result(String complaint, GraphFacts facts, int entitiesMerged, int linksMerged) {}
}
