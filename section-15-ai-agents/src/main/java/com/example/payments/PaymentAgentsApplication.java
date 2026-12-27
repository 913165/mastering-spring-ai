package com.example.payments;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PaymentAgentsApplication {

	public static void main(String[] args) {
		// Exit as soon as the lecture's runner is done. Streaming (Lecture 9) leaves
		// HTTP connection threads alive for about a minute; this doesn't wait for them.
		System.exit(SpringApplication.exit(SpringApplication.run(PaymentAgentsApplication.class, args)));
	}

}
