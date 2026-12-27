package com.example.payments.lecture07;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.InteractionRequiredException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Lecture 7: the run pauses for a manager, then resumes with the answer.
 */
@Component
@Profile("lecture07")
public class Lecture07Runner implements CommandLineRunner {

	private final Agent<String, Approval> refunds;

	public Lecture07Runner(Agent<String, Approval> refunds) {
		this.refunds = refunds;
	}

	@Override
	public void run(String... args) {
		System.out.println("\n=== Lecture 7: a manager approves the refund ===");
		try {
			this.refunds.result("INC-1042: customer charged twice for orders ORD-5531 (89.00 EUR) "
					+ "and ORD-5532 (42.50 EUR) on gateway-eu").output();
			System.out.println("Finished without asking anyone (not expected here)");
		}
		catch (InteractionRequiredException e) {
			// The run is paused. Show the question to the manager.
			System.out.println("\nPAUSED. Question for the manager:\n" + e.getPayload());
			System.out.println("\nCheckpoint files on disk: " + countFiles(RefundApprovalConfig.CHECKPOINT_DIR));

			// ... later, the manager answers. Resume the same run with a typed Approval.
			Approval a = this.refunds.resumeResult(e.getRunId(), new Approval(true, "Verified")).output();
			System.out.println("\nRESUMED. Manager's answer: " + a);
			System.out.println("Checkpoint files on disk: " + countFiles(RefundApprovalConfig.CHECKPOINT_DIR)
					+ "  (deleted when the run completes)");
		}
	}

	private static long countFiles(File dir) {
		if (!dir.exists()) {
			return 0;
		}
		try (Stream<Path> files = Files.walk(dir.toPath())) {
			return files.filter(Files::isRegularFile).count();
		}
		catch (IOException ex) {
			throw new UncheckedIOException(ex);
		}
	}

}
