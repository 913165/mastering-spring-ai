package com.floorbank.support.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.Map;

public class ExchangeRateTools {

    private static final Logger log = LoggerFactory.getLogger(ExchangeRateTools.class);

    // Sample rates for this demo: units of the currency for one rupee
    private final Map<String, Double> ratesPerRupee = Map.of(
            "USD", 0.0117, "EUR", 0.0108, "GBP", 0.0093,
            "AED", 0.0430, "SGD", 0.0158, "JPY", 1.78);

    @Tool(name = "exchangeRate", description = "Get how many units of one currency you get for one Indian rupee")
    public double exchangeRate(@ToolParam(description = "The currency code, for example USD") String currency) {
        log.info("Tool called: exchangeRate({})", currency);
        return ratesPerRupee.getOrDefault(currency.toUpperCase(), 0.0);
    }
}
