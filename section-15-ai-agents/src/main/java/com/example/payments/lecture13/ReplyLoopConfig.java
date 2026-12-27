package com.example.payments.lecture13;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.chatclient.ChatClientAgent;
import org.springframework.ai.agent.graph.GraphAgent;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.graph.Graph;
import org.springframework.ai.graph.Node;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Lecture 13: the evaluator-optimizer workflow. One agent writes, another scores, and we loop.
 */
@Configuration
@Profile("lecture13")
public class ReplyLoopConfig {

	private static final int PASS_SCORE = 4;

	private static final int MAX_ROUNDS = 3;

	/** What the writer gets: the situation, plus the last draft and its feedback after round one. */
	public record Attempt(String situation, String draft, String feedback, int round) {
	}

	public record Draft(String situation, String text, int round) {
	}

	/** The evaluator's typed answer. */
	public record Review(int score, String feedback) {
	}

	public record Scored(Draft draft, Review review) {
	}

	@Bean
	Agent<String, String> replyWriter(ChatModel chatModel) {
		Agent<String, String> writer = ChatClientAgent.of(ChatClient.builder(chatModel)
			.defaultSystem("You write short replies to customers of an online store whose card payment failed. "
					+ "Plain text, one paragraph, no greeting or sign-off.")
			.build());
		Agent<String, Review> evaluator = ChatClientAgent.of(ChatClient.builder(chatModel)
			.defaultSystem("""
					You review replies to customers whose card payment failed. Score from 1 to 5.
					A 5 apologises, says the customer was not charged, gives one clear next step,
					never shows internal error codes, and stays under 80 words.
					Showing an internal error code means a score of 3 or lower.
					In the feedback, say in one sentence what to fix.""")
			.build(), Review.class);

		// Optimizer: write a first draft, or improve the last one using the feedback
		Node<Attempt, Draft> write = Node.builder("write")
			.inputType(Attempt.class).outputType(Draft.class)
			.action(a -> new Draft(a.situation(), writer.result(a.round() == 1
					? "Write a reply. Situation: " + a.situation()
					: "Improve this reply. Situation: " + a.situation() + "\nReply: " + a.draft()
							+ "\nFeedback: " + a.feedback()).output(), a.round()))
			.build();

		// Evaluator: score the draft
		Node<Draft, Scored> review = Node.builder("review")
			.inputType(Draft.class).outputType(Scored.class)
			.action(d -> {
				Review r = evaluator.result(d.text()).output();
				System.out.println("Round " + d.round() + " : score " + r.score() + " - " + r.feedback());
				return new Scored(d, r);
			})
			.build();

		Graph<String, String> graph = Graph.builder()
			.inputType(String.class).outputType(String.class)
			.build(g -> g
				.transformingEdge(g.start, write, s -> new Attempt(s, "", "", 1))
				.edge(write, review)
				// Good enough, or out of rounds: finish with the draft
				.edge(review, g.end, s -> s.review().score() >= PASS_SCORE || s.draft().round() >= MAX_ROUNDS,
						s -> s.draft().text())
				// Otherwise, loop back to the writer with the feedback
				.transformingEdge(review, write, s -> new Attempt(s.draft().situation(), s.draft().text(),
						s.review().feedback(), s.draft().round() + 1)));

		return GraphAgent.builder(graph).build();
	}

}
