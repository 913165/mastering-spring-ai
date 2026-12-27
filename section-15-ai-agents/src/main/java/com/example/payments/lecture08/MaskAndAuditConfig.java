package com.example.payments.lecture08;

import com.example.payments.domain.Triage;
import com.example.payments.lecture04.FakePaymentStore;
import com.example.payments.lecture04.FakeStatusPage;
import com.example.payments.lecture04.PaymentOpsTools;

import org.springframework.ai.agent.Agent;
import org.springframework.ai.agent.AgentListener;
import org.springframework.ai.agent.graph.ModelGraphAgent;
import org.springframework.ai.agent.graph.builtins.ToolCallLoop;
import org.springframework.ai.agent.model.ModelCallInterceptor;
import org.springframework.ai.agent.tools.ToolEvent.ToolCallStartedEvent;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Lecture 8: the Lecture 4 investigator, plus a listener and an interceptor.
 */
@Configuration
@Profile("lecture08")
public class MaskAndAuditConfig {

	@Bean
	AuditLog auditLog() {
		return new AuditLog();
	}

	@Bean
	Agent<String, Triage> investigator(ChatModel chatModel, AuditLog auditLog) {
		FakePaymentStore payments = new FakePaymentStore();
		FakeStatusPage statusPage = new FakeStatusPage();
		return ModelGraphAgent
			.builder(ToolCallLoop.create(Triage.class), chatModel)
			.tools(new PaymentOpsTools(payments, statusPage))
			.instructions("You investigate online payment failures. Use the tools. "
				+ "Keep the likely cause and the next action to one short sentence each.")
			// Listener: observes every tool call, asynchronously, for the audit trail
			.listener(AgentListener.of(ToolCallStartedEvent.class,
				e -> auditLog.record(e)))
			// Interceptor: wraps every model call, masks the prompt, then proceeds
			.enable(pipeline -> pipeline.installInterceptor(
				(ModelCallInterceptor) (jp, prompt, ctx) ->
					jp.proceed(PiiMasker.mask(prompt), ctx)))
			.build();
	}

}
