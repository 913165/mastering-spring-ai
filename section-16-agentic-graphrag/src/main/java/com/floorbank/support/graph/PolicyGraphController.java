package com.floorbank.support.graph;

import java.util.List;
import java.util.Map;

import org.neo4j.driver.Driver;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.neo4j.Neo4jVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PolicyGraphController {

    private static final List<Document> POLICIES = List.of(
            policy("POL-01", "Savings Plus", "limits",
                    "Savings Plus accounts can send up to 2,00,000 rupees a day by instant payment. New accounts are limited to 50,000 rupees a day for their first 30 days."),
            policy("POL-02", "Savings Plus", "interest",
                    "Savings Plus pays 3.5 percent interest a year, credited every quarter, on balances above 10,000 rupees."),
            policy("POL-03", "Business Current", "limits",
                    "Business Current accounts have no limit on the number of transfers, and a daily transfer limit of 10,00,000 rupees."),
            policy("POL-04", "Platinum Debit Card", "card",
                    "The Platinum Debit Card has a daily cash withdrawal limit of 1,00,000 rupees and free airport lounge access twice a quarter."),
            policy("POL-05", "All products", "fraud",
                    "When an account is frozen for suspected fraud, every account that shares a device with it is reviewed within 24 hours. Outgoing transfers above 25,000 rupees from those accounts are held until the review ends."),
            policy("POL-06", "All products", "fraud",
                    "Money that leaves an account within 30 minutes of arriving, in amounts above 50,000 rupees, is treated as a possible mule pattern and sent to the fraud team."),
            policy("POL-07", "All products", "complaints",
                    "A customer who reports an unauthorised transfer within 3 days is refunded in full once the investigation confirms the fraud."));

    private final Neo4jVectorStore graphPolicyStore;
    private final Driver graphDriver;

    public PolicyGraphController(@Qualifier("graphPolicyStore") Neo4jVectorStore graphPolicyStore, Driver graphDriver) {
        this.graphPolicyStore = graphPolicyStore;
        this.graphDriver = graphDriver;
    }

    @GetMapping("/graph/policies/load")
    public Map<String, Object> load() {
        graphPolicyStore.add(POLICIES);
        long links = graphDriver.executableQuery("""
                MATCH (c:PolicyChunk), (p:Product)
                WHERE c.`metadata.product` = p.name OR c.`metadata.product` = 'All products'
                MERGE (c)-[:COVERS]->(p)
                RETURN count(*) AS links""")
                .execute().records().getFirst().get("links").asLong();
        return Map.of("chunks", POLICIES.size(), "coversLinks", links);
    }

    @GetMapping("/graph/policies/search")
    public List<Hit> search(@RequestParam String q, @RequestParam(required = false) String topic) {
        SearchRequest.Builder request = SearchRequest.builder().query(q).topK(2);
        if (topic != null) {
            request.filterExpression("topic == '" + topic + "'");
        }
        return graphPolicyStore.similaritySearch(request.build()).stream()
                .map(d -> new Hit(d.getId(), (String) d.getMetadata().get("product"),
                        Math.round(d.getScore() * 1000) / 1000.0, d.getText()))
                .toList();
    }

    private static Document policy(String id, String product, String topic, String text) {
        return Document.builder().id(id).text(text).metadata(Map.of("product", product, "topic", topic)).build();
    }

    public record Hit(String id, String product, double score, String text) {}
}
