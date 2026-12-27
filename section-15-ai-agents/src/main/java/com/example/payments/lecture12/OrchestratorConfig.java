package com.example.payments.lecture12;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
 * Lecture 12: the orchestrator-workers workflow. The model plans the work at run time.
 */
@Configuration
@Profile("lecture12")
public class OrchestratorConfig {

	/** One piece of work: which worker, and what it should do. */
	public record Task(Worker worker, String instruction) {
	}

	/** The orchestrator's plan. */
	public record Plan(List<Task> tasks) {
	}

	/** The plan, together with the incident it is for. */
	public record Assignment(String incident, List<Task> tasks) {
	}

	@Bean
	Agent<String, String> incidentLead(ChatModel chatModel) {
		// The workers. The "facts" stand in for real data sources.
		Map<Worker, Agent<String, String>> workers = Map.of(
				Worker.PAYMENTS_DATA, worker(chatModel, "You analyse payment data. Facts: 412 refund disputes "
						+ "this week, 294 last week. 63% of the new ones are for orders shipped with the courier QuickShip."),
				Worker.FRAUD, worker(chatModel, "You are a fraud analyst. Facts: no rise in stolen card signals. "
						+ "Most new disputes say 'item not received'."),
				Worker.CUSTOMER_COMMS, worker(chatModel, "You write short, friendly notices for customers. "
						+ "Never mention internal systems or partners by name."));

		// 1. The orchestrator plans: it picks only the workers this incident needs
		Node<String, Assignment> plan = AgentNodes.builder("plan")
			.inputType(String.class).outputType(Assignment.class)
			.actionWithModel((incident, ctx) -> {
				Plan p = ctx.callStructured(new UserMessage("You lead an incident team with these workers: "
						+ Arrays.toString(Worker.values()) + ". Pick only the workers this incident needs, and give "
						+ "each one a short, one-sentence instruction. Incident: " + incident), Plan.class).value();
				p.tasks().forEach(t -> System.out.println("Plan    : " + t.worker() + " -> " + t.instruction()));
				return new Assignment(incident, p.tasks());
			})
			.build();

		// 2. The workers: each one does only its own task
		Node<Assignment, String> work = AgentNodes.builder("work")
			.inputType(Assignment.class).outputType(String.class)
			.action(a -> a.tasks().stream()
				.map(t -> t.worker() + ": " + workers.get(t.worker()).result(t.instruction()).output())
				.collect(Collectors.joining("\n", "Incident: " + a.incident() + "\nFindings:\n", "")))
			.build();

		// 3. The orchestrator combines the findings into one answer
		Node<String, String> synthesize = AgentNodes.builder("synthesize")
			.inputType(String.class).outputType(String.class)
			.actionWithModel((findings, ctx) -> ctx.call(new UserMessage(
					"Combine these findings into one summary of at most four sentences:\n" + findings)).getText())
			.build();

		Graph<String, String> graph = Graph.sequence(plan).then(work).then(synthesize).build();
		return ModelGraphAgent.builder(graph, chatModel).build();
	}

	private static Agent<String, String> worker(ChatModel chatModel, String instructions) {
		ChatClient client = ChatClient.builder(chatModel)
			.defaultSystem(instructions + " Answer in at most two sentences.")
			.build();
		return ChatClientAgent.of(client);
	}

}
