package com.example.payments.lecture11;

import org.springframework.ai.agent.Agent;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Lecture 11: sends one message for each desk through the routing workflow.
 */
@Component
@Profile("lecture11")
public class Lecture11Runner implements CommandLineRunner {

	private final Agent<String, String> supportDesk;

	public Lecture11Runner(Agent<String, String> supportDesk) {
		this.supportDesk = supportDesk;
	}

	@Override
	public void run(String... args) {
		System.out.println("\n=== Lecture 11: routing workflow ===");
		ask("I was charged twice for order 4471. Please give me my money back.");
		ask("There is a 1250 USD charge from your store on my card, but I never ordered anything.");
		ask("Every time I click Pay, the page spins and then says something went wrong.");
	}

	private void ask(String message) {
		System.out.println("\nCustomer: " + message);
		System.out.println("Reply   : " + this.supportDesk.result(message).output());
	}

}
