package com.example.payments.lecture05;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.ai.agent.tools.AgentTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Lecture 5, example B: let the model call a fraud agent as a tool.
 */
@Configuration
@Profile("lecture05")
public class FraudToolConfig {

	@Bean
	Agent<String, String> fraudCheck(ChatModel chatModel) {
		ChatClient fraudClient = ChatClient.builder(chatModel)
			.defaultSystem("You are a fraud analyst. Score the payment from 0 to 100 for fraud risk "
					+ "and list the signals. Be brief.")
			.defaultAdvisors(new PrintCallsAdvisor("fraudCheck"))   // only so we can see each call
			.build();

		// The name and description become the tool's name and description
		return ChatClientAgent.builder(fraudClient)
			.name("fraudCheck")
			.description("Scores a payment for fraud signals")
			.build();
	}

	@Bean
	ChatClient opsBot(ChatModel chatModel, @Qualifier("fraudCheck") Agent<String, String> fraudCheck) {
		// One line turns the agent into a tool for any ChatClient
		return ChatClient.builder(chatModel)
			.defaultSystem("You help payment operations engineers.")
			.defaultTools(AgentTools.asToolCallback(fraudCheck))
			.build();
	}

}
