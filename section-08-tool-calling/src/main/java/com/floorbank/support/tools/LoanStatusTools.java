package com.floorbank.support.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.math.BigDecimal;

public class LoanStatusTools {

    private static final Logger log = LoggerFactory.getLogger(LoanStatusTools.class);

    public record LoanStatus(String loanId, String customer, String status, BigDecimal outstandingInRupees) {
    }

    @Tool(description = "Get the status and outstanding amount of a Floor Bank loan, by loan id, for example L-501")
    public LoanStatus loanStatus(@ToolParam(description = "The loan id") String loanId) {
        log.info("Tool called: loanStatus({})", loanId);
        return switch (loanId) {
            case "L-501" -> new LoanStatus("L-501", "Arjun Rao", "ACTIVE", new BigDecimal("412500.00"));
            case "L-502" -> throw new IllegalStateException(
                    "Connection to cbs-loans-07.internal:5432 timed out after 3000 ms");
            default -> throw new IllegalArgumentException("No loan with id " + loanId);
        };
    }
}
