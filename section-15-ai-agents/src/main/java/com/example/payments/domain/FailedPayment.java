package com.example.payments.domain;

import java.math.BigDecimal;

/** A card payment that failed in our online store: the agent's input. */
public record FailedPayment(String paymentId, BigDecimal amount, String currency,
		String gateway, String errorCode, String customerEmail) {
}
