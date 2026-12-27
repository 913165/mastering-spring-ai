package com.floorbank.support.graph;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;

import org.neo4j.driver.Driver;

import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GraphSeedController {

    private final Driver graphDriver;

    public GraphSeedController(Driver graphDriver) {
        this.graphDriver = graphDriver;
    }

    @GetMapping("/graph/seed")
    public Map<String, Long> seed() throws IOException {
        String script = new ClassPathResource("graph/floorbank-graph.cypher")
                .getContentAsString(StandardCharsets.UTF_8);
        Arrays.stream(script.split(";"))
                .map(String::strip)
                .filter(statement -> !statement.isEmpty())
                .forEach(statement -> graphDriver.executableQuery(statement).execute());
        return counts();
    }

    @GetMapping("/graph/counts")
    public Map<String, Long> counts() {
        Map<String, Long> counts = new TreeMap<>();
        graphDriver.executableQuery("MATCH (n) RETURN labels(n)[0] AS label, count(*) AS total")
                .execute().records()
                .forEach(r -> counts.put(r.get("label").asString(), r.get("total").asLong()));
        graphDriver.executableQuery("MATCH ()-[r]->() RETURN type(r) AS type, count(*) AS total")
                .execute().records()
                .forEach(r -> counts.put(r.get("type").asString(), r.get("total").asLong()));
        return counts;
    }
}
