package com.example.payments.lecture08;

import com.example.payments.domain.Triage;

import org.springframework.ai.agent.Agent;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Lecture 8: personal data is masked before every model call, and every tool call is audited.
 */
@Component
@Profile("lecture08")
public class Lecture08Runner implements CommandLineRunner {

	private final Agent<String, Triage> investigator;

	private final AuditLog auditLog;

	public Lecture08Runner(Agent<String, Triage> investigator, AuditLog auditLog) {
		this.investigator = investigator;
		this.auditLog = auditLog;
	}

	@Override
	public void run(String... args) throws Exception {
		System.out.println("\n=== Lecture 8: mask customer data, audit every tool call ===");
		System.out.println("(agent called on " + AuditLog.describe(Thread.currentThread()) + ")");
		Triage t = this.investigator.result("Customer jane.doe@example.com, card 4111 1111 1111 1111, "
				+ "reports declines on gateway-eu in the last 30 minutes. Investigate.").output();

		System.out.println("\nCategory    : " + t.category());
		System.out.println("Severity    : " + t.severity());
		System.out.println("Likely cause: " + t.likelyCause());
		System.out.println("Next action : " + t.nextAction());

		Thread.sleep(500); // listeners are asynchronous: give the last events a moment
		System.out.println("\nTool calls in the audit log: " + this.auditLog.size());
	}

}
