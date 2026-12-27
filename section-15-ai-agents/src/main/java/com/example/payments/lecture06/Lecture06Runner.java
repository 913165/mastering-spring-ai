package com.example.payments.lecture06;

import java.util.List;

import org.springframework.ai.agent.Agent;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Lecture 6: one call runs three health checks in parallel.
 */
@Component
@Profile("lecture06")
public class Lecture06Runner implements CommandLineRunner {

	private final Agent<String, List<Health>> healthCheck;

	public Lecture06Runner(Agent<String, List<Health>> healthCheck) {
		this.healthCheck = healthCheck;
	}

	@Override
	public void run(String... args) {
		System.out.println("\n=== Lecture 6: parallel health check ===");
		long start = System.currentTimeMillis();
		List<Health> results = this.healthCheck
			.result("Card payment failures spiked at 09:40. What is the current health of your system?")
			.output();
		long total = System.currentTimeMillis() - start;

		// all() keeps declaration order: gateway, bank, fraud service
		System.out.println();
		for (Health h : results) {
			System.out.println((h.up() ? "UP   " : "DOWN ") + h.system() + " : " + h.detail());
		}
		System.out.println("\nTotal time: " + total + " ms  (about the slowest check, not the sum)");
	}

}
