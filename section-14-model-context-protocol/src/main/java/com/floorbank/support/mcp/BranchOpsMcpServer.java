package com.floorbank.support.mcp;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.stereotype.Component;

@Component
public class BranchOpsMcpServer {

    private static final Map<String, Cash> CASH = Map.of(
            "FB-MUM-014", new Cash("Andheri West", 3_850_000, 5_000_000),
            "FB-MUM-022", new Cash("Powai", 920_000, 4_000_000),
            "FB-NMU-031", new Cash("Vashi", 4_100_000, 3_500_000),
            "FB-PUN-007", new Cash("Koregaon Park", 2_200_000, 3_000_000));

    private final List<Ticket> tickets = new CopyOnWriteArrayList<>();
    private final AtomicInteger nextId = new AtomicInteger(1001);

    @McpTool(name = "cash_position",
            description = "Cash held at a Floor Bank branch in rupees, against its insured limit. Status is LOW below 30 percent of the limit and OVER above it.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public CashPosition cashPosition(
            @McpToolParam(description = "Branch code, for example FB-MUM-014") String branchCode) {
        Cash cash = CASH.get(branchCode.toUpperCase());
        if (cash == null) {
            throw new IllegalArgumentException("No Floor Bank branch has the code " + branchCode);
        }
        String status = cash.held() > cash.limit() ? "OVER" : cash.held() < cash.limit() * 0.3 ? "LOW" : "OK";
        return new CashPosition(branchCode.toUpperCase(), cash.branch(), cash.held(), cash.limit(), status);
    }

    @McpTool(name = "raise_service_ticket",
            description = "Raise a service ticket for a branch problem, such as a cash machine fault or a cash pickup. Returns the ticket id.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = false, destructiveHint = false))
    public String raiseServiceTicket(McpSyncRequestContext context,
            @McpToolParam(description = "Branch code, for example FB-MUM-022") String branchCode,
            @McpToolParam(description = "What needs doing, in a few words") String issue,
            @McpToolParam(description = "LOW, MEDIUM or HIGH") String priority) {
        Ticket ticket = new Ticket("SR-" + nextId.getAndIncrement(), branchCode.toUpperCase(), issue, priority.toUpperCase());
        tickets.add(ticket);
        context.info("Ticket " + ticket.id() + " raised for " + ticket.branchCode() + ": " + issue);
        return "Ticket " + ticket.id() + " raised for " + ticket.branchCode() + " with " + ticket.priority() + " priority.";
    }

    @McpResource(uri = "floorbank://ops/tickets/open",
            name = "open-service-tickets",
            description = "All open Floor Bank branch service tickets",
            mimeType = "text/plain")
    public String openTickets() {
        if (tickets.isEmpty()) {
            return "No open tickets.";
        }
        return tickets.stream()
                .map(t -> t.id() + " | " + t.branchCode() + " | " + t.priority() + " | " + t.issue())
                .collect(Collectors.joining("\n"));
    }

    record Cash(String branch, long held, long limit) {}

    public record CashPosition(String branchCode, String branch, long cashHeld, long insuredLimit, String status) {}

    public record Ticket(String id, String branchCode, String issue, String priority) {}
}
