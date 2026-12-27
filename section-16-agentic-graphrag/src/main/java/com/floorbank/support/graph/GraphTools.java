package com.floorbank.support.graph;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class GraphTools {

    private static final Logger log = LoggerFactory.getLogger(GraphTools.class);

    private final PolicyGraphController policies;
    private final GraphQueryController queries;
    private final TextToCypherController cypher;

    public GraphTools(PolicyGraphController policies, GraphQueryController queries, TextToCypherController cypher) {
        this.policies = policies;
        this.queries = queries;
        this.cypher = cypher;
    }

    @Tool(description = "Search Floor Bank policy text: limits, interest, fraud rules and refunds")
    public String searchPolicies(@ToolParam(description = "What the policy should cover") String question) {
        log.info("Tool searchPolicies: {}", question);
        return policies.search(question, null).stream()
                .map(h -> h.id() + " (" + h.product() + "): " + h.text())
                .collect(Collectors.joining("\n"));
    }

    @Tool(description = "Accounts whose owners used the same device as the owner of this account")
    public List<GraphQueryController.DeviceLink> deviceLinks(@ToolParam(description = "Account number, for example FB-SAV-1005") String account) {
        log.info("Tool deviceLinks: {}", account);
        return queries.deviceLinks(account);
    }

    @Tool(description = "Where money went from this account, following transfers up to three hops")
    public List<GraphQueryController.Trail> moneyTrail(@ToolParam(description = "Account number") String account) {
        log.info("Tool moneyTrail: {}", account);
        return queries.moneyTrail(account, 3);
    }

    @Tool(description = "Answer any other question about customers, accounts, devices, merchants or branches with a read-only graph query")
    public TextToCypherController.Result queryGraph(@ToolParam(description = "The question, in plain words") String question) {
        log.info("Tool queryGraph: {}", question);
        return cypher.ask(question);
    }
}
