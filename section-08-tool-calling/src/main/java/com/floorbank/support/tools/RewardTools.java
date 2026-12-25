package com.floorbank.support.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RewardTools {

    private static final Logger log = LoggerFactory.getLogger(RewardTools.class);

    private final SessionService sessionService;
    private final Map<String, Integer> points = new ConcurrentHashMap<>(Map.of(
            "Meghna Pillai", 12000,
            "Tom Fletcher", 3500));

    public RewardTools(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Tool(description = "Get the reward points balance of the customer in this conversation")
    public int pointsBalance(ToolContext toolContext) {
        String customer = customerOf(toolContext);
        log.info("Tool called: pointsBalance for {}", customer);
        return points.getOrDefault(customer, 0);
    }

    @Tool(description = "Redeem reward points of the customer in this conversation, as a credit of 25 paise per point")
    public String redeemPoints(@ToolParam(description = "How many points to redeem") int pointsToRedeem,
            ToolContext toolContext) {
        String customer = customerOf(toolContext);
        log.info("Tool called: redeemPoints({}) for {}", pointsToRedeem, customer);
        int left = points.merge(customer, -pointsToRedeem, Integer::sum);
        return "Redeemed " + pointsToRedeem + " points for a credit of " + (pointsToRedeem / 4) + " rupees. "
                + left + " points left.";
    }

    private String customerOf(ToolContext toolContext) {
        String sessionId = (String) toolContext.getContext().get(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY);
        return (String) sessionService.findById(sessionId).metadata().get("customer");
    }
}
