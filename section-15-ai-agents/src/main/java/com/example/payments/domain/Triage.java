package com.example.payments.domain;

/** The agent's typed answer: the agent's output. */
public record Triage(Category category, Severity severity, String likelyCause, String nextAction) {
}
