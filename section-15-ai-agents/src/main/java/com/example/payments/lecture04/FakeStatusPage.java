package com.example.payments.lecture04;

/**
 * Stand-in for a gateway status page, so the example runs anywhere.
 */
public class FakeStatusPage {

	public String statusOf(String gateway) {
		return switch (gateway) {
			case "gateway-eu" -> "DEGRADED: issuer connectivity errors since 09:38 UTC";
			default -> "OPERATIONAL";
		};
	}

}
