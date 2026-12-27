package com.example.payments.lecture07;

import java.io.File;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.checkpoint.CheckpointFeature;
import org.springframework.ai.agent.checkpoint.FileCheckpointStore;
import org.springframework.ai.agent.graph.ModelGraphAgent;
import org.springframework.ai.agent.graph.builtins.AgentNodes;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.graph.Graph;
import org.springframework.ai.graph.Node;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Lecture 7: the model proposes refunds, then a manager approves them.
 */
@Configuration
@Profile("lecture07")
public class RefundApprovalConfig {

	/** Where checkpoints are saved, so a pause survives a restart. */
	static final File CHECKPOINT_DIR = new File("target/lecture07-checkpoints");

	@Bean
	Agent<String, Approval> refunds(ChatModel chatModel) {
		// Two nodes: the model proposes, then an interrupt asks a manager
		Node<String, AssistantMessage> propose = AgentNodes.callModel("propose");
		Node<String, Approval> approve = AgentNodes.interrupt("approve",
			String.class, Approval.class, text -> "Approve this refund?\n" + text);

		// incident -> prompt -> proposal -> text -> approval
		Graph<String, Approval> graph = Graph.sequence().inputType(String.class)
			.transform(incident -> "Propose refunds for: " + incident
					+ ". List each refund with order and amount, in at most three lines.")
			.then(propose)
			.transform(AssistantMessage::getText)
			.then(approve)
			.build();

		// Checkpoints on disk make the pause durable
		return ModelGraphAgent.builder(graph, chatModel)
			.enable(new CheckpointFeature(new FileCheckpointStore(CHECKPOINT_DIR)))
			.build();
	}

}
