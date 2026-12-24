package com.floorbank.support.model;

import java.math.BigDecimal;

public record TransactionSummary(String merchant, BigDecimal amount, String category, String risk) {
}
