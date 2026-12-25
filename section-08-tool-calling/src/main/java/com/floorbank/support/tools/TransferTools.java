package com.floorbank.support.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;

public class TransferTools {

    private static final Logger log = LoggerFactory.getLogger(TransferTools.class);

    private final AtomicInteger next = new AtomicInteger(7001);

    @Tool(description = "Transfer money from the customer's Floor Bank account to a saved payee",
            requiresConfirmation = true)
    public String transferMoney(
            @ToolParam(description = "The payee's full name") String payee,
            @ToolParam(description = "The amount in rupees") BigDecimal amount) {
        log.info("Tool called: transferMoney({}, {})", payee, amount);
        return "Transferred " + amount + " rupees to " + payee + ". Reference TRF-" + next.getAndIncrement() + ".";
    }
}
