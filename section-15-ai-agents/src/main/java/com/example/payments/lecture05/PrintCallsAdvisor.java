package com.example.payments.lecture05;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;

/**
 * Prints each call to an agent's client, so you can see when the model decided to use it.
 * Not needed for the agent to work.
 */
class PrintCallsAdvisor implements CallAdvisor {

	private final String agentName;

	PrintCallsAdvisor(String agentName) {
		this.agentName = agentName;
	}

	@Override
	public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
		System.out.println("  [agent as tool] " + this.agentName + " called with: "
				+ request.prompt().getUserMessage().getText());
		return chain.nextCall(request);
	}

	@Override
	public String getName() {
		return "printCalls";
	}

	@Override
	public int getOrder() {
		return 0;
	}

}
