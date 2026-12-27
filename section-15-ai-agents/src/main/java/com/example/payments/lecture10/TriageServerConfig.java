package com.example.payments.lecture10;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.example.payments.domain.Triage;
import com.example.payments.lecture04.FakePaymentStore;
import com.example.payments.lecture04.FakeStatusPage;
import com.example.payments.lecture04.PaymentOpsTools;
import org.a2aproject.sdk.spec.AgentCapabilities;
import org.a2aproject.sdk.spec.AgentCard;
import org.a2aproject.sdk.spec.AgentInterface;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.a2a.server.autoconfigure.AdvertisedAgent;
import org.springframework.ai.agent.graph.ModelGraphAgent;
import org.springframework.ai.agent.graph.builtins.ToolCallLoop;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Lecture 10, our team: serve the triage agent over A2A, so other teams can call it.
 */
@Configuration
@Profile("lecture10")
public class TriageServerConfig {

	static final String BASE_URL = "http://localhost:18080";

	/** Threads that run incoming A2A tasks. */
	@Bean(destroyMethod = "shutdownNow")
	ExecutorService a2aExecutor() {
		return Executors.newCachedThreadPool();
	}

	/** The same investigator as Lecture 4. */
	@Bean
	Agent<String, Triage> investigator(ChatModel chatModel) {
		return ModelGraphAgent
			.builder(ToolCallLoop.create(Triage.class), chatModel)
			.tools(new PaymentOpsTools(new FakePaymentStore(), new FakeStatusPage()))
			.instructions("You investigate online payment failures. Use the tools. "
				+ "Keep the likely cause and the next action to one short sentence each.")
			.build();
	}

	@Bean
	AdvertisedAgent paymentTriage(Agent<String, Triage> investigator, ExecutorService executor) {
		AgentCard card = AgentCard.builder()
			.name("paymentTriage")
			.supportedInterfaces(List.of(new AgentInterface(
					"JSONRPC", BASE_URL + "/paymentTriage")))
			// the slide leaves these out; the A2A SDK requires them
			.description("Investigates failed online payments and returns a triage")
			.version("1.0")
			.capabilities(AgentCapabilities.builder().build())
			.defaultInputModes(List.of("text"))
			.defaultOutputModes(List.of("application/json"))
			.skills(List.of())
			.build();
		return AdvertisedAgent.of(card, investigator, executor);
	}

}
