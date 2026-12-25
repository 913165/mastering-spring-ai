package com.floorbank.support.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Existing code, with no Spring AI annotations
public class LoanCalculator {

    private static final Logger log = LoggerFactory.getLogger(LoanCalculator.class);

    public double monthlyEmi(double principal, double annualRatePercent, int months) {
        log.info("Tool called: monthlyEmi({}, {}, {})", principal, annualRatePercent, months);
        double monthlyRate = annualRatePercent / 12 / 100;
        double factor = Math.pow(1 + monthlyRate, months);
        return Math.round(principal * monthlyRate * factor / (factor - 1) * 100) / 100.0;
    }
}
