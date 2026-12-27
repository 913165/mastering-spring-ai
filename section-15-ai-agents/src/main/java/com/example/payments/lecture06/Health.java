package com.example.payments.lecture06;

/** The result of one health check. */
public record Health(String system, boolean up, String detail) {
}
