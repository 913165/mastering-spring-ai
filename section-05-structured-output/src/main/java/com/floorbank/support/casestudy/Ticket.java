package com.floorbank.support.casestudy;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record Ticket(
        String customerName,
        Team team,
        Priority priority,
        @JsonPropertyDescription("Every charge the customer mentions") List<Charge> charges,
        @JsonPropertyDescription("Short actions for the support agent, in order") List<String> nextSteps,
        @JsonPropertyDescription("A short, polite reply to the customer, in two sentences") String reply) {

    public enum Team { CARDS, PAYMENTS, LOANS, ACCOUNTS }

    public enum Priority { LOW, MEDIUM, HIGH }

    public record Charge(String merchant,
            @JsonPropertyDescription("Amount in rupees, as a whole number") int amount,
            String date) {}
}
