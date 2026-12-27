package com.example.payments.lecture13;

import org.springframework.ai.agent.Agent;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Lecture 13: two customer replies, each improved until the evaluator is happy.
 */
@Component
@Profile("lecture13")
public class Lecture13Runner implements CommandLineRunner {

	private final Agent<String, String> replyWriter;

	public Lecture13Runner(Agent<String, String> replyWriter) {
		this.replyWriter = replyWriter;
	}

	@Override
	public void run(String... args) {
		System.out.println("\n=== Lecture 13: evaluator-optimizer ===");
		reply("Emma's payment of 89 USD for order 5120 failed twice with the error do_not_honor. "
				+ "She asks what is going on.");
		reply("Rohan's payment of 240 USD for order 5134 failed with the error insufficient_funds. "
				+ "He wants to know if he was charged.");
	}

	private void reply(String situation) {
		System.out.println("\nSituation: " + situation);
		System.out.println("Final    : " + this.replyWriter.result(situation).output());
	}

}
