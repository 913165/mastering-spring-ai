package com.example.payments.lecture05;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Lecture 5: runs example A (incident team) and example B (fraud agent as a tool).
 */
@Component
@Profile("lecture05")
public class Lecture05Runner implements CommandLineRunner {

	private final Agent<String, String> incidentTeam;

	private final ChatClient opsBot;

	public Lecture05Runner(@Qualifier("incidentTeam") Agent<String, String> incidentTeam,
			@Qualifier("opsBot") ChatClient opsBot) {
		this.incidentTeam = incidentTeam;
		this.opsBot = opsBot;
	}

	@Override
	public void run(String... args) {
		// Example A: three agents in sequence; the caller sees one agent
		System.out.println("\n=== Example A: incident team ===");
		String customerNotice = this.incidentTeam
			.result("Card payments failing on gateway-eu since 09:40, error issuer_unavailable.")
			.output();
		System.out.println("Customer notice:\n" + customerNotice);

		// Example B: the model decides whether to call the fraud agent
		System.out.println("\n=== Example B: fraud agent as a tool ===");
		ask("Should we refund payment pay_8812? 2499 USD, declined with do_not_honor, "
				+ "and the customer wants the refund sent to a different card.");   // likely calls fraudCheck
		ask("What does the error code do_not_honor mean? One sentence.");          // no fraud check needed
	}

	private void ask(String question) {
		System.out.println("\nQ: " + question);
		System.out.println("A: " + this.opsBot.prompt(question).call().content());
	}

}
