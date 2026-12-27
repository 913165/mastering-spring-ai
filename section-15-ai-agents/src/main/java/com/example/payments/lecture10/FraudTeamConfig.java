package com.example.payments.lecture10;

import java.util.List;
import java.util.concurrent.ExecutorService;

import com.example.payments.domain.FailedPayment;
import org.a2aproject.sdk.spec.AgentCapabilities;
import org.a2aproject.sdk.spec.AgentCard;
import org.a2aproject.sdk.spec.AgentInterface;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.a2a.server.autoconfigure.AdvertisedAgent;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Lecture 10, a stand-in for the fraud team's service. In real life this runs in their
 * application; here the same app serves it, so the example runs on one machine.
 */
@Configuration
@Profile("lecture10")
public class FraudTeamConfig {

	@Bean
	AdvertisedAgent fraudScore(ChatModel chatModel, ExecutorService executor) {
		ChatClient fraudClient = ChatClient.builder(chatModel)
			.defaultSystem("You are a fraud analyst. Score the payment from 0 to 100 for fraud risk, "
					+ "then give one short reason. Answer in one line.")
			.build();
		Agent<FailedPayment, String> fraudAgent = ChatClientAgent.builder(fraudClient)
			.name("fraudScore")
			.description("Scores a failed payment for fraud risk")
			.inputType(FailedPayment.class, p -> {
				System.out.println("  [fraud team] received a typed FailedPayment: " + p.paymentId());
				return "Payment " + p.paymentId() + ": " + p.amount() + " " + p.currency()
						+ " on " + p.gateway() + ", error " + p.errorCode();
			})
			.build();
		AgentCard card = AgentCard.builder()
			.name("fraudScore")
			.description("Scores a failed payment for fraud risk")
			.version("1.0")
			.capabilities(AgentCapabilities.builder().build())
			.defaultInputModes(List.of("application/json"))
			.defaultOutputModes(List.of("text"))
			.skills(List.of())
			.supportedInterfaces(List.of(new AgentInterface(
					"JSONRPC", TriageServerConfig.BASE_URL + "/fraudScore")))
			.build();
		return AdvertisedAgent.of(card, fraudAgent, executor);
	}

}
