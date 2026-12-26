package com.floorbank.support.filters;

import java.util.List;

public final class OfferCatalog {

    public record Offer(String code, String product, String city, String segment, double rate,
                        int minAmount, int tenureMonths, int launchYear, String text) {
    }

    public static final List<Offer> OFFERS = List.of(
            new Offer("HL-PUN", "home loan", "Pune", "salaried", 8.4, 500000, 360, 2025,
                    "Home loan for salaried customers, with a floating rate and no prepayment charge."),
            new Offer("HL-DEL", "home loan", "Delhi", "salaried", 8.6, 500000, 300, 2024,
                    "Floating rate home loan for salaried buyers, with no charge for paying early."),
            new Offer("HL-MUM", "home loan", "Mumbai", "business", 8.9, 1000000, 240, 2026,
                    "Home loan for business owners, with a floating rate and part prepayment allowed."),
            new Offer("CL-PUN", "car loan", "Pune", "salaried", 9.1, 200000, 84, 2025,
                    "New car loan covering up to 90 percent of the on-road price."),
            new Offer("CL-CHE", "car loan", "Chennai", "business", 9.4, 300000, 60, 2026,
                    "Car loan for business owners, for new and used cars."),
            new Offer("FD-PUN", "fixed deposit", "Pune", "senior", 7.6, 10000, 12, 2026,
                    "One year fixed deposit with an extra half percent for senior citizens."),
            new Offer("FD-DEL", "fixed deposit", "Delhi", "senior", 7.5, 10000, 24, 2025,
                    "Two year fixed deposit for senior citizens, with monthly interest payouts."),
            new Offer("FD-MUM", "fixed deposit", "Mumbai", "salaried", 7.1, 5000, 12, 2024,
                    "One year fixed deposit that can be opened in the app from 5,000 rupees."),
            new Offer("SA-CHE", "savings account", "Chennai", "student", 3.0, 0, 0, 2026,
                    "Zero balance savings account for students, with a free debit card."),
            new Offer("SA-MUM", "savings account", "Mumbai", "senior", 3.5, 1000, 0, 2025,
                    "Savings account for senior citizens, with free cheque books and doorstep banking."),
            new Offer("PL-DEL", "personal loan", "Delhi", "salaried", 11.5, 50000, 60, 2026,
                    "Personal loan for salaried customers, approved within a day."),
            new Offer("EL-CHE", "education loan", "Chennai", "student", 9.8, 100000, 120, 2024,
                    "Education loan for studies in India or abroad, with repayment starting after the course."));

    private OfferCatalog() {
    }
}
