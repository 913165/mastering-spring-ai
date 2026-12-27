# Payment agents: course examples

The examples grow one lecture at a time. This version covers **Lectures 1 to 13**.

| Lecture | Package | What it shows |
|---|---|---|
| 1. From a chat call to an agent | `lecture01` | `Agent<FailedPayment, Triage>` built with `ChatClientAgent` |
| 2. Module by module | `pom.xml` | Adds the `spring-ai-agent-session` module. One shared version property keeps all agent modules in step. No new Java code. |
| 3. Memory | `lecture03` | An ops assistant that keeps one conversation per incident with `SessionFeature`; the session id is the incident id |
| 4. Agents as graphs | `lecture04` | A: a `ModelGraphAgent` with two tools and the built-in tool call loop, ending on a typed `Triage`. B: a typed graph where the model classifies and a Java rule decides the severity |
| 5. Teams of agents | `lecture05` | A: an incident team (triage, root cause, customer notice) run as one `GraphAgent`, with the notice writer `ISOLATED`. B: a fraud agent turned into a tool with `AgentTools.asToolCallback`; the model decides when to call it |
| 6. Running in parallel | `lecture06` | Three checker agents (gateway, bank, fraud service) in one `AgentNodes.parallel` node with `SelectionPolicy.all()`, wrapped as a single `healthCheck` agent |
| 7. Human approval and durability | `lecture07` | The model proposes refunds, then an `interrupt` node pauses the run for a manager. `CheckpointFeature` with a `FileCheckpointStore` saves the paused run to `target/lecture07-checkpoints`, and `resumeResult` continues it with a typed `Approval` |
| 8. Hooks, interceptors and listeners | `lecture08` | The Lecture 4 investigator with a `ModelCallInterceptor` that masks emails and card numbers before every model call (`PiiMasker`), and an `AgentListener` that writes every tool call to an `AuditLog` |
| 9. Two ways to run an agent | `lecture09` | The same investigator started with `run(...)` instead of `result(...)`; its `TextDelta` events stream to an `OpsDashboard` as the model writes |
| 10. Agents across services with A2A | `lecture10` | Our triage agent and a stand-in fraud team agent served over A2A (JSON-RPC) on port 18080, then called back through `A2ARemoteAgent`, using their agent cards |
| 11. Routing workflow | `lecture11` | A `classify` node asks the model for a typed `Desk`; conditional edges send the original message to exactly one specialist agent (refunds, fraud or technical) |
| 12. Orchestrator-workers workflow | `lecture12` | The model returns a typed `Plan` that picks only the workers an incident needs; plain Java runs each worker agent, and a last step combines the findings |
| 13. Evaluator-optimizer workflow | `lecture13` | A writer agent drafts a customer reply, an evaluator agent returns a typed `Review` (score and feedback), and a conditional edge loops back until the score is 4 or more, for at most 3 rounds |

## Requirements

- JDK 17 or later
- An OpenAI API key

## What changed in Lecture 2

Only `pom.xml` changed. It now adds `spring-ai-agent-session`, which uses the same `${spring-ai-agent.version}` property as the core module. Session memory is used in Lecture 3. For now, check that the project still builds and that Lecture 1 runs unchanged.

## Choose which lecture runs

Each lecture's runner is switched on by a Spring profile. Set it in `src/main/resources/application.properties`:

```properties
spring.profiles.active=lecture13   # or lecture01, lecture03 ... lecture12
```

## Run

```bash
export OPENAI_API_KEY=sk-...        # Windows: set OPENAI_API_KEY=sk-...
./mvnw spring-boot:run              # or run PaymentAgentsApplication from your IDE
```

**Lecture 1** triages one sample failed payment and prints the typed `Triage`.

**Lecture 3** runs one conversation for incident `INC-1042`, then asks the same question in a new incident:

1. The engineer shares context: last week and today both on `gateway-eu`, `issuer_unavailable`.
2. "Declines doubled at 09:40. Why?": the answer uses that context.
3. "Same gateway as last week?": the answer names **gateway-eu**, because the session remembers turn 1.
4. The same question in `INC-2077` gets "I don't know", because a new session starts empty.

**Lecture 4** runs both examples:

```
=== Example A: investigator with tools ===
  [tool] gatewayStatus(gateway-eu) -> DEGRADED: issuer connectivity errors since 09:38 UTC
  [tool] recentFailures(gateway-eu, 30) -> 4 payments
Category    : BANK_OUTAGE
Severity    : ...
=== Example B: model classifies, Java decides ===
pay_7001 35.00 USD insufficient_funds -> P3
pay_7002 4200.00 USD insufficient_funds -> P1      (high value: Java rule)
pay_7003 60.00 USD stolen_card_suspected -> P1     (suspected fraud)
```

The `[tool]` lines show the agent calling the tools on its own. `FakePaymentStore` and `FakeStatusPage`
stand in for a real database and status page, so the example runs anywhere.
In example B the model only picks the category; the severity always comes from the Java rule.

**Lecture 5** runs both examples:

```
=== Example A: incident team ===
  [tool] recentFailures(gateway-eu, ...) -> 4 payments      (root-cause agent using the Lecture 4 tools)
  [tool] gatewayStatus(gateway-eu) -> DEGRADED: ...
Customer notice:
Some card payments may not have gone through ...           (no gateways, error codes or internals)

=== Example B: fraud agent as a tool ===
Q: Should we refund payment pay_8812? ...
  [agent as tool] fraudCheck called with: ...               (the model chose to run a fraud check)
A: ...
Q: What does the error code do_not_honor mean? ...
A: ...                                                       (no fraud check: the model didn't need it)
```

`PrintCallsAdvisor` only prints each call to the fraud agent so you can see the model's choice; the example works without it.

**Lecture 6** runs three health checks at once:

```
=== Lecture 6: parallel health check ===
  [gateway] started on VirtualThread[...]
  [bank] started on VirtualThread[...]
  [fraud-service] started on VirtualThread[...]
  [bank] finished in 1450 ms
  [fraud-service] finished in 1600 ms
  [gateway] finished in 2100 ms

DOWN gateway : gateway-eu degraded since 09:38 UTC, issuer connectivity errors
UP   bank : bank API up, latency normal
UP   fraud-service : no errors

Total time: 2200 ms  (about the slowest check, not the sum)
```

All three start before any finishes: they run in parallel. The results print in declaration order
(gateway, bank, fraud service) even though they finished in a different order. `TimingAdvisor` only prints
the timing; the example works without it. The "facts" in each checker's prompt stand in for real monitoring data.

**Lecture 7** prints the manager's question and how many checkpoint files are on disk while the run is paused, then resumes the same run with `new Approval(true, "Verified")`. The checkpoint files are deleted when the run completes.

**Lecture 8** sends a message that contains an email address and a card number. Each model call prints a `[guardrail]` line with how many it masked, and at the end the runner prints how many tool calls are in the audit log. Listeners run asynchronously, so the runner waits half a second before counting.

**Lecture 9** prints the investigation as it is written, under `[dashboard] live:`, then a one-line summary from `OpsDashboard`.

**Lecture 10** switches the app to a web application on port **18080** (`application-lecture10.properties`). It reads the fraud team's agent card, sends it a typed `FailedPayment`, and prints the fraud score. Then it calls our own triage agent through its card, the way another team would, and prints the typed `Triage`. `FraudTeamConfig` stands in for the other team's service, so the example runs on one machine.

**Lecture 11** sends three customer messages. For each one it prints the `Route:` the classifier picked and the specialist's `Reply`.

**Lecture 12** hands two incidents to the orchestrator. It prints one `Plan` line per chosen worker, then the combined `Summary`. The refund dispute spike usually gets all three workers; the maintenance notice gets only `CUSTOMER_COMMS`. The "facts" in the workers' prompts stand in for real data sources.

**Lecture 13** asks for two customer replies. Each round prints the evaluator's score and feedback, then the final reply. A draft that shows an internal error code scores 3 or lower, so it goes back to the writer.

Sessions are kept in memory here (`InMemorySessionRepository`), so they are lost when the app stops.
The model writes the text, so your output will differ.

## Versions

- Spring Boot 4.2.0
- Spring AI 2.1.0
- Spring AI Agent 0.8.1 (experimental: pin the version)
