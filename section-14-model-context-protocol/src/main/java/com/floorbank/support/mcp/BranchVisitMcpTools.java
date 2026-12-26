package com.floorbank.support.mcp;

import io.modelcontextprotocol.spec.McpSchema.ElicitResult;
import io.modelcontextprotocol.spec.McpSchema.TextContent;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.ai.mcp.annotation.context.StructuredElicitResult;
import org.springframework.stereotype.Component;

@Component
public class BranchVisitMcpTools {

    @McpTool(name = "book_branch_visit",
            description = "Book a visit to a Floor Bank branch. Asks the user for the date and the reason.")
    public String bookBranchVisit(McpSyncRequestContext context,
            @McpToolParam(description = "Branch code, for example FB-PUN-007") String branchCode) {
        if (!context.elicitEnabled()) {
            return "This client can't ask the user for details, so the visit was not booked.";
        }
        StructuredElicitResult<VisitDetails> answer = context.elicit(
                spec -> spec.message("When would you like to visit " + branchCode + ", and why?"),
                VisitDetails.class);
        if (answer.action() != ElicitResult.Action.ACCEPT) {
            return "The user did not give the details, so the visit was not booked.";
        }
        VisitDetails visit = answer.structuredContent();
        return "Visit booked at " + branchCode + " on " + visit.date() + " for: " + visit.reason();
    }

    @McpTool(name = "draft_complaint_reply",
            description = "Draft a short reply to a customer complaint, written by the client's own model")
    public String draftComplaintReply(McpSyncRequestContext context,
            @McpToolParam(description = "The customer's name") String customerName,
            @McpToolParam(description = "The complaint, in the customer's words") String complaint) {
        if (!context.sampleEnabled()) {
            return "This client has no model to draft the reply.";
        }
        var result = context.sample(spec -> spec
                .systemPrompt("You write short, polite replies for Floor Bank. Under 60 words. No promises about money.")
                .message("Customer " + customerName + " wrote: " + complaint)
                .maxTokens(200));
        return ((TextContent) result.content()).text();
    }

    public record VisitDetails(String date, String reason) {}
}
