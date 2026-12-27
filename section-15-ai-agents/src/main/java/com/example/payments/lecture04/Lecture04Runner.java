package com.example.payments.lecture04;

import java.math.BigDecimal;

import com.example.payments.domain.FailedPayment;
import com.example.payments.domain.Severity;
import com.example.payments.domain.Triage;

import org.springframework.ai.agent.Agent;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Lecture 4: runs example A (tools) and example B (classify, then a Java rule).
 */
@Component
@Profile("lecture04")
public class Lecture04Runner implements CommandLineRunner {

	private final Agent<String, Triage> investigator;

	private final Agent<FailedPayment, Severity> severityAgent;

	public Lecture04Runner(Agent<String, Triage> investigator, Agent<FailedPayment, Severity> severityAgent) {
		this.investigator = investigator;
		this.severityAgent = severityAgent;
	}

	@Override
	public void run(String... args) {
		// Example A: the agent decides which tools to call, then returns a typed Triage
		System.out.println("\n=== Example A: investigator with tools ===");
		Triage t = this.investigator.result("Declines on gateway-eu jumped in the last 30 minutes. Investigate.").output();
		System.out.println("Category    : " + t.category());
		System.out.println("Severity    : " + t.severity());
		System.out.println("Likely cause: " + t.likelyCause());
		System.out.println("Next action : " + t.nextAction());

		// Example B: the model only classifies; the severity comes from a Java rule
		System.out.println("\n=== Example B: model classifies, Java decides ===");
		check(new FailedPayment("pay_7001", new BigDecimal("35.00"), "USD", "gateway-us",
				"insufficient_funds", "f@example.com"));                       // small decline -> P3
		check(new FailedPayment("pay_7002", new BigDecimal("4200.00"), "USD", "gateway-us",
				"insufficient_funds", "g@example.com"));                       // high value    -> P1
		check(new FailedPayment("pay_7003", new BigDecimal("60.00"), "USD", "gateway-us",
				"stolen_card_suspected", "h@example.com"));                    // fraud         -> P1
	}

	private void check(FailedPayment p) {
		Severity s = this.severityAgent.result(p).output();
		System.out.println(p.paymentId() + " " + p.amount() + " " + p.currency() + " " + p.errorCode() + " -> " + s);
	}

}
