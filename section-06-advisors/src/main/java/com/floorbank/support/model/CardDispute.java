package com.floorbank.support.model;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record CardDispute(
        Merchant merchant,
        @JsonPropertyDescription("Amount in rupees, as a whole number") int amount,
        DisputeReason reason,
        boolean blockCard) {
}
