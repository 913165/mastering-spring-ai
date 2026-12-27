package com.floorbank.support.graph;

import org.neo4j.driver.Driver;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GraphStatusController {

    private final Driver graphDriver;

    public GraphStatusController(Driver graphDriver) {
        this.graphDriver = graphDriver;
    }

    @GetMapping("/graph/status")
    public Status status() {
        var server = graphDriver.executableQuery(
                "CALL dbms.components() YIELD name, versions, edition RETURN name, versions[0] AS version, edition")
                .execute().records().getFirst();
        long nodes = graphDriver.executableQuery("MATCH (n) RETURN count(n) AS nodes")
                .execute().records().getFirst().get("nodes").asLong();
        return new Status(server.get("name").asString() + " " + server.get("version").asString(),
                server.get("edition").asString(), nodes);
    }

    public record Status(String server, String edition, long nodes) {}
}
