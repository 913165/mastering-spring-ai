package com.floorbank.support.policysearch;

import java.util.List;

public final class PolicyLibrary {

    public record Policy(String code, String category, String title, String text) {
    }

    public static final List<Policy> POLICIES = List.of(
            new Policy("ACC-01", "accounts", "Minimum balance",
                    "A regular savings account must keep an average monthly balance of 5,000 rupees. Below that, a charge of 250 rupees applies each month."),
            new Policy("ACC-02", "accounts", "Dormant accounts",
                    "An account with no customer transaction for two years becomes dormant. Visit any branch with a photo ID to make it active again."),
            new Policy("ACC-03", "accounts", "Joint accounts",
                    "A joint account can have up to four holders. Each holder can operate it alone unless the mandate says jointly."),
            new Policy("CRD-01", "cards", "Lost or stolen card",
                    "Block a lost or stolen card at once from the app or by calling 1800 200 2100. You are not liable for transactions after the block."),
            new Policy("CRD-02", "cards", "Card limits",
                    "The daily cash withdrawal limit on a classic debit card is 40,000 rupees. You can lower it in the app at any time."),
            new Policy("CRD-03", "cards", "Using your card abroad",
                    "Turn on international use in the app before you travel. A 3.5 percent markup applies to foreign currency transactions."),
            new Policy("LON-01", "loans", "Home loan prepayment",
                    "Home loans on a floating rate can be prepaid in part or in full at any time, with no prepayment charge."),
            new Policy("LON-02", "loans", "Personal loan eligibility",
                    "Salaried customers aged 21 to 58 with a monthly income of at least 25,000 rupees can apply for a personal loan."),
            new Policy("LON-03", "loans", "Missed instalments",
                    "A missed loan instalment attracts a late fee of 500 rupees and is reported to credit bureaus after 30 days."),
            new Policy("DIG-01", "digital", "UPI transfer limits",
                    "UPI transfers are limited to 1 lakh rupees a day. A new payee can receive up to 5,000 rupees in the first 24 hours."),
            new Policy("DIG-02", "digital", "Changing your mobile number",
                    "To change your registered mobile number, visit a branch or use your debit card at a Floor Bank ATM. The change takes up to 24 hours."),
            new Policy("DIG-03", "digital", "Suspicious messages",
                    "Floor Bank never asks for your PIN, password or one-time code. Forward suspicious messages to report@floorbank.example."));

    private PolicyLibrary() {
    }
}
