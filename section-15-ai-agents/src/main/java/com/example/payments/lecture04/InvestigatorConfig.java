package com.example.payments.lecture04;

import com.example.payments.domain.Triage;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.graph.ModelGraphAgent;
import org.springframework.ai.agent.graph.builtins.ToolCallLoop;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Lecture 4, example A: an investigator that checks real systems.
 * ModelGraphAgent runs the built-in tool call loop and ends on a typed Triage.
 */
@Configuration
@Profile("lecture04")
public class InvestigatorConfig {

	@Bean
	Agent<String, Triage> investigator(ChatModel chatModel) {
		return ModelGraphAgent
			.builder(ToolCallLoop.create(Triage.class), chatModel)
			.tools(new PaymentOpsTools(new FakePaymentStore(), new FakeStatusPage()))
			.instructions("You investigate online payment failures. Use the tools.")
			.build();
	}

}
