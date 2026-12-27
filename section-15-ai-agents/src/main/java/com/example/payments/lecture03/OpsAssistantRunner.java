package com.example.payments.lecture03;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.RunIdentification;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Lecture 3: one conversation per incident.
 * The follow-up questions only work because the agent remembers earlier turns.
 */
@Component
@Profile("lecture03")
public class OpsAssistantRunner implements CommandLineRunner {

	// Asks the model to name the gateway, so it cannot guess a plain "yes"
	private static final String SAME_GATEWAY = "Same gateway as last week? Name the gateway in one sentence. "
			+ "If nobody told you, just say: I don't know.";

	private final Agent<String, String> ops;

	public OpsAssistantRunner(Agent<String, String> opsAssistant) {
		this.ops = opsAssistant;
	}

	@Override
	public void run(String... args) {
		// Session id = the incident id: everyone on INC-1042 continues one conversation
		var inc = RunIdentification.forSession("INC-1042");

		// Turn 1: an engineer shares what they know
		ask("Context: last week's incident was on gateway-eu, error code issuer_unavailable. "
				+ "Today 85% of failed payments are on gateway-eu, error code issuer_unavailable. "
				+ "Acknowledge in one sentence.", inc);

		// Turn 2 and 3: short follow-ups that rely on the earlier turn
		ask("Declines doubled at 09:40. Why? Answer in two sentences.", inc);
		ask(SAME_GATEWAY, inc);

		// A different incident starts with an empty conversation
		var other = RunIdentification.forSession("INC-2077");
		ask(SAME_GATEWAY, other);
	}

	private void ask(String question, RunIdentification run) {
		System.out.println("\n[" + run.sessionId() + "] Q: " + question);
		System.out.println("A: " + this.ops.result(question, run).output());
	}

}
