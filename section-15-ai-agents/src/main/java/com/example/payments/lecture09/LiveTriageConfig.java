package com.example.payments.lecture09;

import com.example.payments.domain.Triage;
import com.example.payments.lecture04.FakePaymentStore;
import com.example.payments.lecture04.FakeStatusPage;
import com.example.payments.lecture04.PaymentOpsTools;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.graph.ModelGraphAgent;
import org.springframework.ai.agent.graph.builtins.ToolCallLoop;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Lecture 9: the same investigator as Lecture 4. Only the way we run it changes.
 */
@Configuration
@Profile("lecture09")
public class LiveTriageConfig {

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
	OpsDashboard dashboard() {
		return new OpsDashboard();
	}

}
