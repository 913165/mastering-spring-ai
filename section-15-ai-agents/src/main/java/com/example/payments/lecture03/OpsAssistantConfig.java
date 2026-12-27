package com.example.payments.lecture03;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.ai.agent.session.SessionFeature;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Lecture 3: memory.
 * An ops assistant that keeps one conversation per incident.
 */
@Configuration
@Profile("lecture03")
public class OpsAssistantConfig {

	/**
	 * Where conversations are kept. In memory here, so the example runs with
	 * nothing else installed; it is lost when the app stops.
	 */
	@Bean
	SessionService sessionService() {
		return DefaultSessionService.builder()
			.sessionRepository(InMemorySessionRepository.builder().build())
			.build();
	}

	@Bean
	Agent<String, String> opsAssistant(ChatClient.Builder builder, SessionService sessions) {
		ChatClient client = builder
			.defaultSystem("You help payment ops engineers with incidents.")
			.build();

		return ChatClientAgent.builder(client)
			.name("opsAssistant")
			.description("Answers questions about payment incidents")
			// Keep the conversation in a session; after 20 turns, keep only the last 10
			.enable(new SessionFeature(sessions,
					new TurnCountTrigger(20),
					WindowCompactionStrategy.builder().lastTurns(10).build()))
			.build();
	}

}
