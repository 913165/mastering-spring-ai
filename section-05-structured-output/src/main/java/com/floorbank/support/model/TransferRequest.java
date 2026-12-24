package com.floorbank.support.model;

public record TransferRequest(String payee, int amount, String method, String when) {
}
