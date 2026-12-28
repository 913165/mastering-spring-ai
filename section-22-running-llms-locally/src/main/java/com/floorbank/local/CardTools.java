package com.floorbank.local;

import java.util.Map;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

public class CardTools {

    private static final Map<String, String> CARD_STATUS = Map.of(
            "Kabir", "BLOCKED after three wrong PIN attempts. It unblocks automatically after 24 hours.",
            "Grace", "ACTIVE. No blocks or limits.");

    @Tool(description = "Get the current status of a Floor Bank customer's debit card")
    public String cardStatus(@ToolParam(description = "The customer's first name") String customer) {
        System.out.println("Tool called: cardStatus(" + customer + ")");
        return CARD_STATUS.getOrDefault(customer, "No card found for this customer.");
    }
}
