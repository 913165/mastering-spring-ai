package com.example.payments.lecture12;

import org.springframework.ai.agent.Agent;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Lecture 12: two incidents. The orchestrator plans a different team for each.
 */
@Component
@Profile("lecture12")
public class Lecture12Runner implements CommandLineRunner {

	private final Agent<String, String> incidentLead;

	public Lecture12Runner(Agent<String, String> incidentLead) {
		this.incidentLead = incidentLead;
	}

	@Override
	public void run(String... args) {
		System.out.println("\n=== Lecture 12: orchestrator-workers ===");
		handle("Refund disputes are up 40% this week. Find out why, and tell affected customers what to do.");
		handle("Checkout will be down for maintenance on Sunday from 02:00 to 03:00 UTC. Let customers know.");
	}

	private void handle(String incident) {
		System.out.println("\nIncident: " + incident);
		System.out.println("Summary : " + this.incidentLead.result(incident).output());
	}

}
