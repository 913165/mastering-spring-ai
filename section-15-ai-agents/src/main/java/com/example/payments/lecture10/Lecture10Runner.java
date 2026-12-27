package com.example.payments.lecture10;

import java.math.BigDecimal;

import com.example.payments.domain.FailedPayment;
import com.example.payments.domain.Triage;
import org.a2aproject.sdk.A2A;
import org.a2aproject.sdk.spec.AgentCard;
import org.a2aproject.sdk.spec.DataPart;
import tools.jackson.databind.json.JsonMapper;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.a2a.client.A2ARemoteAgent;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Lecture 10: call both agents over A2A, through HTTP, the way another service would.
 */
@Component
@Profile("lecture10")
public class Lecture10Runner implements CommandLineRunner {

	private static final JsonMapper JSON = new JsonMapper();

	@Override
	public void run(String... args) throws Exception {
		System.out.println("\n=== Lecture 10: agents across services with A2A ===");

		// 1. Call the fraud team's agent: read its card, then use it as a typed Agent
		AgentCard fraudTeamCard = A2A.getAgentCard(TriageServerConfig.BASE_URL + "/fraudScore");
		System.out.println("Fraud team's card: " + fraudTeamCard.name() + " at "
				+ fraudTeamCard.supportedInterfaces().get(0).url());

		Agent<FailedPayment, String> fraudScore = A2ARemoteAgent
			.builder(fraudTeamCard)          // their agent card
			.inputType(FailedPayment.class)  // sent as a DataPart
			.outputType(String.class)        // text of the artifact
			.build();

		FailedPayment payment = new FailedPayment("pay_9102", new BigDecimal("1250.00"), "EUR",
				"gateway-eu", "issuer_unavailable", "b@example.com");
		System.out.println("Fraud score: " + fraudScore.result(payment).output());

		// 2. Another team calls OUR triage agent, the same way
		AgentCard triageCard = A2A.getAgentCard(TriageServerConfig.BASE_URL + "/paymentTriage");
		System.out.println("\nOur card: " + triageCard.name() + " at "
				+ triageCard.supportedInterfaces().get(0).url());

		Agent<String, Triage> remoteTriage = A2ARemoteAgent
			.builder(triageCard)
			.inputType(String.class)
			// a typed reply needs a converter: the triage comes back as JSON in a DataPart
			.outputConverter(Triage.class, (artifacts, context) -> JSON.convertValue(
					((DataPart) artifacts.get(0).parts().get(0)).data(), Triage.class))
			.build();

		Triage t = remoteTriage.result("Declines spiking on gateway-eu").output();
		System.out.println("Triage over A2A: " + t.category() + ", " + t.severity());
		System.out.println("Likely cause: " + t.likelyCause());
	}

}
