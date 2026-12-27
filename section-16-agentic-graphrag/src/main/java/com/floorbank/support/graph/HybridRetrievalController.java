package com.floorbank.support.graph;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.neo4j.driver.Driver;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.neo4j.Neo4jVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HybridRetrievalController {

    private static final String SYSTEM = """
            You are the support assistant of Floor Bank. Answer only from the context.
            If the context does not settle the question, say what is missing. Answer in at most three sentences.
            """;

    private final ChatClient chatClient;
    private final Neo4jVectorStore graphPolicyStore;
    private final Driver graphDriver;

    public HybridRetrievalController(OpenAiChatModel chatModel,
            @Qualifier("graphPolicyStore") Neo4jVectorStore graphPolicyStore, Driver graphDriver) {
        this.chatClient = ChatClient.create(chatModel);
        this.graphPolicyStore = graphPolicyStore;
        this.graphDriver = graphDriver;
    }

    @GetMapping("/graph/hybrid/vector-only")
    public Answer vectorOnly(@RequestParam String question) {
        List<Document> chunks = policies(question);
        String context = "Policies:\n" + text(chunks);
        return new Answer(answer(context, question), ids(chunks), List.of());
    }

    @GetMapping("/graph/hybrid/ask")
    public Answer ask(@RequestParam String account, @RequestParam String question) {
        List<Document> chunks = policies(question);
        List<String> facts = accountFacts(account);
        Map<String, String> linked = linkedPolicies(account);
        chunks.forEach(d -> linked.remove(d.getId()));
        String context = "Policies:\n" + text(chunks) + "\n" + linkedText(linked)
                + "\nFacts from the graph:\n" + String.join("\n", facts);
        List<String> ids = new ArrayList<>(ids(chunks));
        ids.addAll(linked.keySet());
        return new Answer(answer(context, question), ids, facts);
    }

    private List<Document> policies(String question) {
        return graphPolicyStore.similaritySearch(SearchRequest.builder().query(question).topK(2).build());
    }

    private List<String> accountFacts(String account) {
        var r = graphDriver.executableQuery("""
                MATCH (c:Customer)-[:OWNS]->(a:Account {number: $account})-[:OF_PRODUCT]->(p:Product)
                OPTIONAL MATCH (c)-[:USED]->(:Device)<-[:USED]-(:Customer)-[:OWNS]->(f:Account {status: 'FROZEN'})
                WITH c, a, p, duration.inDays(a.opened, date('2026-12-26')).days AS ageDays, collect(DISTINCT f.number) AS frozenLinks
                RETURN c.name AS customer, a.status AS status, p.name AS product, ageDays, frozenLinks""")
                .withParameters(Map.of("account", account)).execute().records().getFirst();
        long ageDays = r.get("ageDays").asLong();
        return List.of(
                "Account " + account + " belongs to " + r.get("customer").asString() + ", product " + r.get("product").asString(),
                "Status " + r.get("status").asString() + ", opened " + ageDays + " days ago"
                        + (ageDays < 30 ? ", so it is still in its first 30 days" : ""),
                "Shares a device with frozen accounts: " + r.get("frozenLinks").asList(v -> v.asString()));
    }

    private Map<String, String> linkedPolicies(String account) {
        Map<String, String> linked = new LinkedHashMap<>();
        graphDriver.executableQuery("""
                MATCH (:Account {number: $account})-[:OF_PRODUCT]->(:Product)<-[:COVERS]-(c:PolicyChunk)
                WHERE c.`metadata.topic` IN ['limits', 'fraud']
                RETURN c.id AS id, c.text AS text ORDER BY id""")
                .withParameters(Map.of("account", account)).execute().records()
                .forEach(r -> linked.put(r.get("id").asString(), r.get("text").asString()));
        return linked;
    }

    private static String linkedText(Map<String, String> linked) {
        return linked.entrySet().stream().map(e -> e.getKey() + ": " + e.getValue()).collect(Collectors.joining("\n"));
    }

    private String answer(String context, String question) {
        return chatClient.prompt().system(SYSTEM).user(context + "\n\nQuestion: " + question).call().content();
    }

    private static String text(List<Document> chunks) {
        return chunks.stream().map(d -> d.getId() + ": " + d.getText()).collect(Collectors.joining("\n"));
    }

    private static List<String> ids(List<Document> chunks) {
        return chunks.stream().map(Document::getId).toList();
    }

    public record Answer(String reply, List<String> policies, List<String> facts) {}
}
