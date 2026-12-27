package com.example.payments.lecture09;

/**
 * Lecture 9: a stand-in for the ops dashboard.
 * It shows each piece of text the moment it arrives, and remembers when they came.
 */
public class OpsDashboard {

	private int deltas;

	private long firstNanos;

	private long lastNanos;

	private int column;

	public void append(String text) {
		long now = System.nanoTime();
		if (this.deltas++ == 0) {
			this.firstNanos = now;
		}
		this.lastNanos = now;
		for (char c : text.toCharArray()) {
			// wrap long lines at a space, like a dashboard panel would
			if (c == ' ' && this.column > 110) {
				System.out.print('\n');
				this.column = 0;
				continue;
			}
			System.out.print(c);
			this.column = (c == '\n') ? 0 : this.column + 1;
		}
		System.out.flush();
	}

	public String summary() {
		return this.deltas + " text pieces, arriving over " + (this.lastNanos - this.firstNanos) / 1_000_000 + " ms";
	}

}
