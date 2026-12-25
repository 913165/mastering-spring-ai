package com.floorbank.support.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Function;

public class FixedDepositRates implements Function<FixedDepositRates.Quote, FixedDepositRates.Rate> {

    private static final Logger log = LoggerFactory.getLogger(FixedDepositRates.class);

    public record Quote(int months, boolean seniorCitizen) {
    }

    public record Rate(int months, boolean seniorCitizen, double ratePercent) {
    }

    @Override
    public Rate apply(Quote quote) {
        log.info("Tool called: fixedDepositRate({})", quote);
        double rate = quote.months() >= 12 ? 7.10 : 6.50;
        if (quote.seniorCitizen()) {
            rate += 0.50;
        }
        return new Rate(quote.months(), quote.seniorCitizen(), rate);
    }
}
