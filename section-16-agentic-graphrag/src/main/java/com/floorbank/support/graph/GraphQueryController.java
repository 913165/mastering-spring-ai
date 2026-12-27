package com.floorbank.support.graph;

import java.util.List;
import java.util.Map;

import org.neo4j.driver.Driver;
import org.neo4j.driver.QueryConfig;
import org.neo4j.driver.RoutingControl;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GraphQueryController {

    private static final QueryConfig READ = QueryConfig.builder().withRouting(RoutingControl.READ).build();

    private final Driver graphDriver;

    public GraphQueryController(Driver graphDriver) {
        this.graphDriver = graphDriver;
    }

    @GetMapping("/graph/accounts/{number}/device-links")
    public List<DeviceLink> deviceLinks(@PathVariable String number) {
        return graphDriver.executableQuery("""
                MATCH (:Account {number: $number})<-[:OWNS]-(owner:Customer)-[:USED]->(d:Device)
                      <-[:USED]-(other:Customer)-[:OWNS]->(acc:Account)
                WHERE acc.number <> $number
                RETURN d.id AS device, other.name AS customer, acc.number AS account, acc.status AS status
                ORDER BY account""")
                .withParameters(Map.of("number", number)).withConfig(READ).execute()
                .records().stream()
                .map(r -> new DeviceLink(r.get("device").asString(), r.get("customer").asString(),
                        r.get("account").asString(), r.get("status").asString()))
                .toList();
    }

    @GetMapping("/graph/accounts/{number}/money-trail")
    public List<Trail> moneyTrail(@PathVariable String number, @RequestParam(defaultValue = "3") int hops) {
        int depth = Math.max(1, Math.min(hops, 5));
        return graphDriver.executableQuery("""
                MATCH p = (:Account {number: $number})-[:TRANSFERRED*1..%d]->(:Account)
                RETURN [n IN nodes(p) | n.number] AS accounts, [r IN relationships(p) | r.amount] AS amounts
                ORDER BY length(p)""".formatted(depth))
                .withParameters(Map.of("number", number)).withConfig(READ).execute()
                .records().stream()
                .map(r -> new Trail(r.get("accounts").asList(v -> v.asString()), r.get("amounts").asList(v -> v.asLong())))
                .toList();
    }

    @GetMapping("/graph/path")
    public Path path(@RequestParam String from, @RequestParam String to) {
        var records = graphDriver.executableQuery("""
                MATCH (a:Account {number: $from}), (b:Account {number: $to}),
                      p = shortestPath((a)-[:OWNS|USED|TRANSFERRED|PAID*..6]-(b))
                RETURN [n IN nodes(p) | coalesce(n.number, n.id, n.name)] AS nodes,
                       [r IN relationships(p) | type(r)] AS links""")
                .withParameters(Map.of("from", from, "to", to)).withConfig(READ).execute().records();
        if (records.isEmpty()) {
            return new Path(List.of(), List.of());
        }
        return new Path(records.getFirst().get("nodes").asList(v -> v.asString()),
                records.getFirst().get("links").asList(v -> v.asString()));
    }

    public record DeviceLink(String device, String customer, String account, String status) {}

    public record Trail(List<String> accounts, List<Long> amounts) {}

    public record Path(List<String> nodes, List<String> links) {}
}
