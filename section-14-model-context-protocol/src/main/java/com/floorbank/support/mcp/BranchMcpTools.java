package com.floorbank.support.mcp;

import java.util.List;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class BranchMcpTools {

    private static final List<Branch> BRANCHES = List.of(
            new Branch("FB-MUM-014", "Andheri West", "Mumbai", "10:00 to 14:00", true),
            new Branch("FB-MUM-022", "Powai", "Mumbai", null, true),
            new Branch("FB-NMU-031", "Vashi", "Navi Mumbai", "10:00 to 13:00", false),
            new Branch("FB-PUN-007", "Koregaon Park", "Pune", "10:00 to 14:00", true),
            new Branch("FB-PUN-011", "Hinjewadi", "Pune", null, false));

    @McpTool(name = "find_branches",
            description = "Find Floor Bank branches in a city. Can return only the branches open on Saturday.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public List<Branch> findBranches(
            @McpToolParam(description = "City name, for example Mumbai, Navi Mumbai or Pune") String city,
            @McpToolParam(description = "true to return only branches open on Saturday", required = false) Boolean openOnSaturday) {
        return BRANCHES.stream()
                .filter(branch -> branch.city().equalsIgnoreCase(city))
                .filter(branch -> !Boolean.TRUE.equals(openOnSaturday) || branch.saturdayHours() != null)
                .toList();
    }

    @McpTool(name = "fixed_deposit_rate",
            description = "Floor Bank fixed deposit interest rate for a tenure in months. Senior citizens get 0.5 percent more.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false))
    public DepositRate fixedDepositRate(
            @McpToolParam(description = "Tenure in months, from 6 to 60") int months,
            @McpToolParam(description = "true for customers aged 60 or more", required = false) Boolean seniorCitizen) {
        if (months < 6 || months > 60) {
            throw new IllegalArgumentException("Tenure must be from 6 to 60 months");
        }
        double rate = months < 12 ? 5.75 : months < 24 ? 6.80 : months < 36 ? 7.10 : 6.90;
        boolean senior = Boolean.TRUE.equals(seniorCitizen);
        return new DepositRate(months, senior, senior ? rate + 0.5 : rate);
    }

    public record Branch(String code, String area, String city, String saturdayHours, boolean lockers) {}

    public record DepositRate(int months, boolean seniorCitizen, double ratePercent) {}
}
