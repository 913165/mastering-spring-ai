package com.example.payments.lecture11;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.ai.agent.graph.ModelGraphAgent;
import org.springframework.ai.agent.graph.builtins.AgentNodes;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.graph.Graph;
import org.springframework.ai.graph.Node;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Lecture 11: the routing workflow. One step classifies, then exactly one specialist answers.
 */
@Configuration
@Profile("lecture11")
public class RoutingConfig {

	@Bean
	Agent<String, String> supportDesk(ChatModel chatModel) {
		// Node 1: the model only picks a desk; the original message travels on unchanged
		Node<String, Ticket> classify = AgentNodes.builder("classify")
			.inputType(String.class).outputType(Ticket.class)
			.actionWithModel((message, ctx) -> {
				Desk desk = ctx.callStructured(
						new UserMessage("Pick the desk for this customer message: " + message), Desk.class).value();
				System.out.println("Route: " + desk);   // only so we can see the route
				return new Ticket(desk, message);
			})
			.build();

		// One specialist per desk, each with its own instructions
		Node<String, String> refunds = specialist("refunds", chatModel,
				"You handle refund requests for an online store. Refunds go back to the original card "
						+ "within 5 to 7 business days.");
		Node<String, String> fraud = specialist("fraud", chatModel,
				"You handle payments the customer says they did not make. Tell them we have blocked the card "
						+ "on our side and that they should report the charge to their bank. Never ask for card numbers.");
		Node<String, String> technical = specialist("technical", chatModel,
				"You help customers whose checkout fails. Suggest trying another browser and checking that "
						+ "the card allows online payments.");

		// Conditional edges: only the matching desk runs, and it gets the original message
		Graph<String, String> graph = Graph.builder()
			.inputType(String.class).outputType(String.class)
			.build(g -> g.edge(g.start, classify)
				.edge(classify, refunds, t -> t.desk() == Desk.REFUND, Ticket::message)
				.edge(classify, fraud, t -> t.desk() == Desk.FRAUD, Ticket::message)
				.edge(classify, technical, t -> t.desk() == Desk.TECHNICAL, Ticket::message)
				.edge(refunds, g.end).edge(fraud, g.end).edge(technical, g.end));

		return ModelGraphAgent.builder(graph, chatModel).build();
	}

	private static Node<String, String> specialist(String name, ChatModel chatModel, String instructions) {
		ChatClient client = ChatClient.builder(chatModel)
			.defaultSystem(instructions + " Reply to the customer in at most three sentences.")
			.build();
		return AgentNodes.subAgent(name, ChatClientAgent.of(client));
	}

}
