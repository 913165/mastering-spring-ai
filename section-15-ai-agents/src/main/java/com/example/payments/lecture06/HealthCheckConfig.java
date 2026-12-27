package com.example.payments.lecture06;

import java.util.List;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.SelectionPolicy;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.ai.agent.graph.GraphAgent;
import org.springframework.ai.agent.graph.builtins.AgentNodes;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.graph.Graph;
import org.springframework.ai.graph.Node;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Lecture 6: check the gateway, the bank and the fraud service in parallel.
 */
@Configuration
@Profile("lecture06")
public class HealthCheckConfig {

	@Bean
	Agent<String, List<Health>> healthCheck(ChatModel chatModel) {
		// Each checker has its own client. The "facts" stand in for real monitoring data.
		ChatClient gatewayClient = checker(chatModel, "gateway",
				"You check the payment gateway. Facts: the gateway is DEGRADED since 09:38 UTC "
						+ "with issuer connectivity errors.");
		ChatClient bankClient = checker(chatModel, "bank",
				"You check the acquiring bank. Facts: the bank API is UP, latency normal.");
		ChatClient fraudSvcClient = checker(chatModel, "fraud-service",
				"You check the fraud scoring service. Facts: the service is UP, no errors.");

		// Three checker agents, each returning a typed Health
		Node<String, Health> gateway   = AgentNodes.subAgent("gateway",
				ChatClientAgent.of(gatewayClient, Health.class));
		Node<String, Health> bank      = AgentNodes.subAgent("bank",
				ChatClientAgent.of(bankClient, Health.class));
		Node<String, Health> fraudSvc  = AgentNodes.subAgent("fraud-service",
				ChatClientAgent.of(fraudSvcClient, Health.class));

		// One parallel node runs all three at once and waits for every one
		Node<String, List<Health>> checks = AgentNodes.parallel("health",
				List.of(gateway, bank, fraudSvc),
				SelectionPolicy.all());

		Graph<String, List<Health>> graph = Graph.sequence(checks).build();
		return GraphAgent.builder(graph).build();
	}

	private static ChatClient checker(ChatModel chatModel, String name, String facts) {
		return ChatClient.builder(chatModel)
				.defaultSystem("You are the health checker for the system named '" + name + "'. " + facts
						+ " Report only this system's current health from these facts. Set 'system' to '" + name
						+ "'. Set 'up' to false if the facts say DOWN or DEGRADED, otherwise true.")
				.defaultAdvisors(new TimingAdvisor(name))   // only to show the timing
				.build();
	}

}