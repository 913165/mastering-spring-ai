package com.example.payments.lecture04;

import java.math.BigDecimal;

import com.example.payments.domain.Category;
import com.example.payments.domain.FailedPayment;
import com.example.payments.domain.Severity;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.graph.ModelGraphAgent;
import org.springframework.ai.agent.graph.builtins.AgentNodes;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.graph.Graph;
import org.springframework.ai.graph.Node;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Lecture 4, example B: let the model classify, let Java decide.
 */
@Configuration
@Profile("lecture04")
public class SeverityGraphConfig {

	/** Business rule: at or above this amount, any failure is P1. */
	static final BigDecimal HIGH_VALUE = new BigDecimal("1000.00");

	/** The payment, plus the category the model picked. */
	record Classified(FailedPayment payment, Category category) {}

	@Bean
	Agent<FailedPayment, Severity> severityAgent(ChatModel chatModel) {
		// Node 1: the model reads the error and picks a Category
		Node<FailedPayment, Classified> classify = AgentNodes.builder("classify")
			.inputType(FailedPayment.class).outputType(Classified.class)
			.actionWithModel((p, ctx) -> new Classified(p, ctx.callStructured(
					new UserMessage("Classify this failed payment: " + p),
					Category.class).value()))
			.build();

		// Node 2: plain Java decides the severity. No model.
		Node<Classified, Severity> severity = AgentNodes.builder("severity")
			.inputType(Classified.class).outputType(Severity.class)
			.action(c -> c.category() == Category.SUSPECTED_FRAUD
					|| c.payment().amount().compareTo(HIGH_VALUE) >= 0
						? Severity.P1 : Severity.P3)
			.build();

		// Typed edges: g.edge(g.start, severity) would not compile
		Graph<FailedPayment, Severity> graph = Graph.builder()
			.inputType(FailedPayment.class).outputType(Severity.class)
			.build(g -> g.edge(g.start, classify)
				.edge(classify, severity).edge(severity, g.end));

		return ModelGraphAgent.builder(graph, chatModel).build();
	}

}
