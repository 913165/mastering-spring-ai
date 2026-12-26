package com.floorbank.support.mcp;

import java.util.Map;

import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.stereotype.Component;

@Component
public class BranchMcpResources {

    private static final Map<String, String> BRANCHES = Map.of(
            "FB-MUM-014", "Andheri West, Mumbai. Ground floor, Link Road. Mon to Fri 9:30 to 16:30, Sat 10:00 to 14:00. Lockers available.",
            "FB-NMU-031", "Vashi, Navi Mumbai. Sector 17, near the station. Mon to Fri 9:30 to 16:30, Sat 10:00 to 13:00. No lockers.",
            "FB-PUN-007", "Koregaon Park, Pune. Lane 6, North Main Road. Mon to Fri 9:30 to 16:30, Sat 10:00 to 14:00. Lockers available.");

    @McpResource(uri = "floorbank://rates/fixed-deposit",
            name = "fixed-deposit-rate-card",
            description = "Today's Floor Bank fixed deposit rates for every tenure",
            mimeType = "text/markdown")
    public String rateCard() {
        return """
                # Floor Bank fixed deposit rates
                | Tenure          | Regular | Senior citizen |
                |-----------------|---------|----------------|
                | 6 to 11 months  | 5.75 %  | 6.25 %         |
                | 12 to 23 months | 6.80 %  | 7.30 %         |
                | 24 to 35 months | 7.10 %  | 7.60 %         |
                | 36 to 60 months | 6.90 %  | 7.40 %         |
                """;
    }

    @McpResource(uri = "floorbank://branches/{code}",
            name = "branch-details",
            description = "Address, opening hours and lockers of one Floor Bank branch, by branch code")
    public String branchDetails(String code) {
        return BRANCHES.getOrDefault(code.toUpperCase(), "No Floor Bank branch has the code " + code);
    }
}
