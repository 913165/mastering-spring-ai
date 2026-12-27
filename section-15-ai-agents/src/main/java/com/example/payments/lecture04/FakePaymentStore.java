package com.example.payments.lecture04;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import com.example.payments.domain.FailedPayment;

/**
 * Stand-in for your payments database, so the example runs anywhere.
 * gateway-eu has a burst of issuer_unavailable failures; other gateways are quiet.
 */
public class FakePaymentStore {

	private final List<FailedPayment> failures = List.of(
			new FailedPayment("pay_9101", new BigDecimal("89.00"), "EUR", "gateway-eu", "issuer_unavailable", "a@example.com"),
			new FailedPayment("pay_9102", new BigDecimal("1250.00"), "EUR", "gateway-eu", "issuer_unavailable", "b@example.com"),
			new FailedPayment("pay_9103", new BigDecimal("42.50"), "EUR", "gateway-eu", "issuer_unavailable", "c@example.com"),
			new FailedPayment("pay_9104", new BigDecimal("310.00"), "GBP", "gateway-eu", "issuer_unavailable", "d@example.com"),
			new FailedPayment("pay_9105", new BigDecimal("15.00"), "USD", "gateway-us", "do_not_honor", "e@example.com"));

	public List<FailedPayment> failedSince(String gateway, Duration window) {
		return this.failures.stream().filter(p -> p.gateway().equals(gateway)).toList();
	}

}
