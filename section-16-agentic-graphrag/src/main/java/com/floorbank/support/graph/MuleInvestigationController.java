package com.floorbank.support.graph;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.neo4j.driver.Driver;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MuleInvestigationController {

    private static final String SYSTEM = """
            You explain fraud investigation findings to a Floor Bank analyst, in plain words.
            Use only the findings given. Describe the money chain and the warning signs in at most five sentences.
            Do not say anyone is guilty: the analyst decides.
            """;

    private final ChatClient chatClient;
    private final Driver graphDriver;

    public MuleInvestigationController(OpenAiChatModel chatModel, Driver graphDriver) {
        this.chatClient = ChatClient.create(chatModel);
        this.graphDriver = graphDriver;
    }

    @GetMapping("/graph/mules/investigate")
    public Investigation investigate(@RequestParam String account) {
        List<Hop> chain = graphDriver.executableQuery("""
                MATCH p = (:Account {number: $account})-[:TRANSFERRED*1..5]->(:Account)
                WITH p ORDER BY length(p) DESC LIMIT 1
                UNWIND relationships(p) AS t
                RETURN startNode(t).number AS fromAccount, endNode(t).number AS toAccount,
                       t.amount AS amount, toString(time(t.at)) AS at""")
                .withParameters(Map.of("account", account)).execute().records().stream()
                .map(r -> new Hop(r.get("fromAccount").asString(), r.get("toAccount").asString(),
                        r.get("amount").asLong(), r.get("at").asString().substring(0, 5)))
                .toList();

        List<String> signals = new ArrayList<>();
        graphDriver.executableQuery("""
                MATCH (:Account)-[in:TRANSFERRED]->(mid:Account)-[out:TRANSFERRED]->(:Account)
                WHERE out.amount > 50000 AND duration.between(in.at, out.at).minutes <= 30
                  AND mid.number IN $accounts
                RETURN mid.number AS account, duration.between(in.at, out.at).minutes AS minutes""")
                .withParameters(Map.of("accounts", accounts(chain))).execute().records()
                .forEach(r -> signals.add("Pass-through: " + r.get("account").asString() + " sent the money on within "
                        + r.get("minutes").asLong() + " minutes"));
        graphDriver.executableQuery("""
                MATCH (c:Customer)-[:OWNS]->(a:Account)
                WHERE a.number IN $accounts AND duration.inDays(a.opened, date('2026-12-26')).days < 30
                RETURN a.number AS account, duration.inDays(a.opened, date('2026-12-26')).days AS days""")
                .withParameters(Map.of("accounts", accounts(chain))).execute().records()
                .forEach(r -> signals.add("New account: " + r.get("account").asString() + " was "
                        + r.get("days").asLong() + " days old"));
        graphDriver.executableQuery("""
                MATCH (c:Customer)-[:OWNS]->(a:Account), (c)-[:USED]->(d:Device)
                WHERE a.number IN $accounts
                WITH d, collect(DISTINCT c.name) AS owners WHERE size(owners) > 1
                RETURN d.id AS device, owners""")
                .withParameters(Map.of("accounts", accounts(chain))).execute().records()
                .forEach(r -> signals.add("Shared device: " + r.get("device").asString() + " used by "
                        + String.join(", ", r.get("owners").asList(v -> v.asString()))));

        String findings = "Money chain: " + chain + "\nWarning signs: " + signals;
        String explanation = chatClient.prompt().system(SYSTEM).user(findings).call().content();
        return new Investigation(account, chain, signals, explanation, "REVIEW_BY_FRAUD_TEAM");
    }

    private static List<String> accounts(List<Hop> chain) {
        List<String> accounts = new ArrayList<>();
        chain.forEach(h -> {
            if (!accounts.contains(h.fromAccount())) accounts.add(h.fromAccount());
            if (!accounts.contains(h.toAccount())) accounts.add(h.toAccount());
        });
        return accounts;
    }

    public record Hop(String fromAccount, String toAccount, long amount, String at) {}

    public record Investigation(String account, List<Hop> chain, List<String> signals, String explanation, String nextStep) {}
}
