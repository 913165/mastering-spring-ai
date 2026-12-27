package com.example.payments.lecture09;

import com.example.payments.domain.Triage;
import io.spring.streamsource.Source;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.AgentEvent;
import org.springframework.ai.agent.AgentRun;
import org.springframework.ai.agent.model.ModelEvent.ModelFrameEvent;
import org.springframework.ai.chat.model.frame.ChatModelFrame.TextDelta;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Lecture 9: run the investigator asynchronously and stream its text to the dashboard.
 */
@Component
@Profile("lecture09")
public class Lecture09Runner implements CommandLineRunner {

	private final Agent<String, Triage> investigator;

	private final OpsDashboard dashboard;

	public Lecture09Runner(Agent<String, Triage> investigator, OpsDashboard dashboard) {
		this.investigator = investigator;
		this.dashboard = dashboard;
	}

	@Override
	public void run(String... args) throws Exception { // receiveNext() can throw IOException
		System.out.println("\n=== Lecture 9: stream the investigation to the ops dashboard ===");
		System.out.println("[dashboard] live:");

		try (AgentRun<Triage> run = this.investigator.run("Declines spiking on gateway-eu")) {
			Source<AgentEvent> events = run.events();
			while (events.receiveNext()) {
				if (events.next() instanceof ModelFrameEvent event
						&& event.frame() instanceof TextDelta delta) {
					this.dashboard.append(delta.text());
				}
			}
		}

		System.out.println("\n\n[dashboard] " + this.dashboard.summary());
	}

}
