package com.example.payments.lecture04;

import java.time.Duration;
import java.util.List;

import com.example.payments.domain.FailedPayment;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * Lecture 4, example A: two normal Spring AI tools.
 * Each call is printed, so you can see the agent using them.
 */
public class PaymentOpsTools {

	private final FakePaymentStore payments;

	private final FakeStatusPage statusPage;

	public PaymentOpsTools(FakePaymentStore payments, FakeStatusPage statusPage) {
		this.payments = payments;
		this.statusPage = statusPage;
	}

	@Tool(description = "Failed payments for a gateway in the last N minutes")
	public List<FailedPayment> recentFailures(@ToolParam(description = "Gateway id, for example gateway-eu") String gateway,
			@ToolParam(description = "How many minutes to look back") int minutes) {
		List<FailedPayment> result = this.payments.failedSince(gateway, Duration.ofMinutes(minutes));
		System.out.println("  [tool] recentFailures(" + gateway + ", " + minutes + ") -> " + result.size() + " payments");
		return result;
	}

	@Tool(description = "Current status of a payment gateway")
	public String gatewayStatus(@ToolParam(description = "Gateway id, for example gateway-eu") String gateway) {
		String status = this.statusPage.statusOf(gateway);
		System.out.println("  [tool] gatewayStatus(" + gateway + ") -> " + status);
		return status;
	}

}
