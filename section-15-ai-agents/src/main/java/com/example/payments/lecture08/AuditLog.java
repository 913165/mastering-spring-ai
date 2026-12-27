package com.example.payments.lecture08;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.ai.agent.tools.ToolEvent.ToolCallStartedEvent;

/**
 * Lecture 8: a stand-in for your compliance audit store.
 * It keeps every tool call in memory and prints it with the thread it ran on.
 */
public class AuditLog {

	private final List<ToolCallStartedEvent> entries = new CopyOnWriteArrayList<>();

	public void record(ToolCallStartedEvent e) {
		this.entries.add(e);
		System.out.println("  [audit] tool=" + e.name() + " args=" + e.arguments()
				+ " (on " + describe(Thread.currentThread()) + ")");
	}

	/** Listener threads can be unnamed, so fall back to the thread's own description. */
	static String describe(Thread t) {
		return t.getName().isEmpty() ? t.toString() : "thread " + t.getName();
	}

	public int size() {
		return this.entries.size();
	}

}
