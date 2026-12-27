package com.example.payments.lecture05;

import com.example.payments.domain.Triage;
import com.example.payments.lecture04.FakePaymentStore;
import com.example.payments.lecture04.FakeStatusPage;
import com.example.payments.lecture04.PaymentOpsTools;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.ExecutionContextPropagation;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.ai.agent.graph.GraphAgent;
import org.springframework.ai.agent.graph.ModelGraphAgent;
import org.springframework.ai.agent.graph.builtins.AgentNodes;
import org.springframework.ai.agent.graph.builtins.ToolCallLoop;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.graph.Graph;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Lecture 5, example A: an incident team of three agents, run as one graph.
 */
@Configuration
@Profile("lecture05")
public class IncidentTeamConfig {

	@Bean
	Agent<String, String> incidentTeam(ChatModel chatModel) {
		ChatClient triageClient = ChatClient.builder(chatModel)
			.defaultSystem("You triage failed card payments for an online store.")
			.build();
		ChatClient noticeClient = ChatClient.builder(chatModel)
			.defaultSystem("You write short, friendly notices for customers about payment problems. "
					+ "Never mention internal systems, gateways, error codes or engineers. At most four sentences.")
			.build();

		// Three agents, each with its own model, prompt and tools
		Agent<String, Triage> triage = ChatClientAgent.of(triageClient, Triage.class);
		Agent<String, String> rootCause = ModelGraphAgent
			.builder(ToolCallLoop.create(), chatModel)
			.tools(new PaymentOpsTools(new FakePaymentStore(), new FakeStatusPage())).build();
		Agent<String, String> notice = ChatClientAgent.of(noticeClient);

		// A sequence: triage, then investigate, then write the customer notice
		Graph<String, String> graph = Graph
			.sequence(AgentNodes.subAgent("triage", triage))
			.transform(Triage::toString)                       // Triage -> String for the next agent
			.then(AgentNodes.subAgent("root-cause", rootCause))
			.then(AgentNodes.subAgent("notice", notice,
					ExecutionContextPropagation.ISOLATED))       // sees only the summary passed to it
			.build();

		// The whole team is one agent
		return GraphAgent.builder(graph).build();
	}

}
