package com.floorbank.support.model;

public record DisputeTicket(String category, int priority, boolean refundRequested, String summary) {
}
