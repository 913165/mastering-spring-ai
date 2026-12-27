package com.example.payments.domain;

/** What kind of failure it is. */
public enum Category {

	CARD_DECLINED, GATEWAY_TIMEOUT, BANK_OUTAGE, SUSPECTED_FRAUD

}
