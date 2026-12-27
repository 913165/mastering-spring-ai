package com.example.payments.lecture06;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;

/**
 * Prints when each checker starts and finishes, and on which thread,
 * so you can see the branches running at the same time. Not needed for the agent to work.
 */
class TimingAdvisor implements CallAdvisor {

	private final String checker;

	TimingAdvisor(String checker) {
		this.checker = checker;
	}

	@Override
	public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
		long start = System.currentTimeMillis();
		System.out.println("  [" + this.checker + "] started on " + Thread.currentThread());
		ChatClientResponse response = chain.nextCall(request);
		System.out.println("  [" + this.checker + "] finished in " + (System.currentTimeMillis() - start) + " ms");
		return response;
	}

	@Override
	public String getName() {
		return "timing";
	}

	@Override
	public int getOrder() {
		return 0;
	}

}
