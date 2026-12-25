package com.floorbank.support.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class TransactionTools {

    private static final Logger log = LoggerFactory.getLogger(TransactionTools.class);

    public record Transaction(String date, String description, BigDecimal amountInRupees) {
    }

    private final Map<String, List<Transaction>> transactions = Map.of(
            // Priya Nair
            "CUST-11", List.of(
                    new Transaction("2026-12-20", "Electricity bill", new BigDecimal("-2340.00")),
                    new Transaction("2026-12-22", "Salary credit", new BigDecimal("85000.00")),
                    new Transaction("2026-12-23", "Groceries", new BigDecimal("-1875.50"))),
            // George Hill
            "CUST-12", List.of(
                    new Transaction("2026-12-21", "Rent transfer", new BigDecimal("-32000.00")),
                    new Transaction("2026-12-24", "Refund, online order", new BigDecimal("1299.00"))));

    @Tool(description = "Get the recent transactions of the signed-in customer. Negative amounts are debits.")
    public List<Transaction> recentTransactions(ToolContext toolContext) {
        String customerId = (String) toolContext.getContext().get("customerId");
        log.info("Tool called: recentTransactions for {}", customerId);
        return transactions.getOrDefault(customerId, List.of());
    }
}
