package com.example.payments.lecture01;

import java.math.BigDecimal;

import com.example.payments.domain.FailedPayment;
import com.example.payments.domain.Severity;
import com.example.payments.domain.Triage;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Lecture 1: your first agent.
 * A failed payment goes in, a typed Triage comes out.
 * Runs when the "lecture01" profile is active.
 */
@Component
@Profile("lecture01")
public class FirstAgentRunner implements CommandLineRunner {

	private final ChatClient chatClient;

	public FirstAgentRunner(ChatClient.Builder builder) {
		this.chatClient = builder.build();
	}

	@Override
	public void run(String... args) {
		// 1. Wrap the ChatClient as an agent with a typed input and a typed output
		Agent<FailedPayment, Triage> triage = ChatClientAgent.builder(this.chatClient)
			.inputType(FailedPayment.class, p -> "Triage this failed payment: " + p)
			.outputType(Triage.class)
			.build();

		// 2. A sample failed payment
		FailedPayment payment = new FailedPayment("pay_8812", new BigDecimal("2499.00"), "USD",
				"gateway-eu", "do_not_honor", "alex@example.com");

		// 3. One call returns a typed Triage
		Triage t = triage.result(payment).output();

		System.out.println("Category    : " + t.category());
		System.out.println("Severity    : " + t.severity());
		System.out.println("Likely cause: " + t.likelyCause());
		System.out.println("Next action : " + t.nextAction());

		// 4. Plain Java from here on
		if (t.severity() == Severity.P1) {
			System.out.println(">>> P1: paging the on-call engineer");
		}
	}

}
