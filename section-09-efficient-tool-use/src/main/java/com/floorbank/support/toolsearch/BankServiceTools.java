package com.floorbank.support.toolsearch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

public class BankServiceTools {

    private static final Logger log = LoggerFactory.getLogger(BankServiceTools.class);

    private String called(String tool, Object... args) {
        log.info("Tool called: {}{}", tool, java.util.Arrays.toString(args));
        return tool;
    }

    // ---- Accounts ----

    @Tool(description = "Get the current balance of a savings or current account")
    public String accountBalance(@ToolParam(description = "Account id, for example FB-1042") String accountId) {
        called("accountBalance", accountId);
        return "Balance of " + accountId + ": 48,250.75 rupees";
    }

    @Tool(description = "Get the last five transactions of an account")
    public String miniStatement(@ToolParam(description = "Account id") String accountId) {
        called("miniStatement", accountId);
        return "Electricity bill 2,140; Salary credit 85,000; Grocery store 1,860; ATM cash 5,000; Mobile recharge 399";
    }

    @Tool(description = "Get the account type, branch and IFSC code of an account")
    public String accountDetails(@ToolParam(description = "Account id") String accountId) {
        called("accountDetails", accountId);
        return accountId + ": savings account, Pune branch, IFSC FLRB0000412";
    }

    @Tool(description = "Change the mobile number registered on an account")
    public String updateMobileNumber(@ToolParam(description = "Account id") String accountId,
                                     @ToolParam(description = "New 10 digit mobile number") String mobile) {
        called("updateMobileNumber", accountId, mobile);
        return "Mobile number of " + accountId + " will be updated within 24 hours";
    }

    // ---- Cards ----

    @Tool(description = "List the debit and credit cards of a customer")
    public String listCards(@ToolParam(description = "Customer name") String customer) {
        called("listCards", customer);
        return "C-301 debit card ending 4417, C-302 credit card ending 9025";
    }

    @Tool(description = "Block a lost or stolen debit or credit card")
    public String blockCard(@ToolParam(description = "Card id, for example C-301") String cardId) {
        called("blockCard", cardId);
        return "Card " + cardId + " is blocked";
    }

    @Tool(description = "Set the daily spending limit of a card")
    public String setCardLimit(@ToolParam(description = "Card id") String cardId,
                               @ToolParam(description = "Daily limit in rupees") int limit) {
        called("setCardLimit", cardId, limit);
        return "Daily limit of " + cardId + " is now " + limit + " rupees";
    }

    @Tool(description = "Order a replacement for a damaged or blocked card")
    public String replaceCard(@ToolParam(description = "Card id") String cardId) {
        called("replaceCard", cardId);
        return "A new card for " + cardId + " will arrive in 7 working days";
    }

    // ---- Loans ----

    @Tool(description = "Get the outstanding amount and next due date of a loan")
    public String loanStatus(@ToolParam(description = "Loan id, for example L-501") String loanId) {
        called("loanStatus", loanId);
        return loanId + ": 4,12,500 rupees outstanding, next instalment due on the 5th";
    }

    @Tool(description = "Calculate the monthly instalment of a loan")
    public String monthlyInstalment(@ToolParam(description = "Loan amount in rupees") double amount,
                                    @ToolParam(description = "Yearly interest rate in percent") double rate,
                                    @ToolParam(description = "Loan term in years") int years) {
        called("monthlyInstalment", amount, rate, years);
        double r = rate / 12 / 100;
        int n = years * 12;
        return String.format("%.0f rupees a month", amount * r * Math.pow(1 + r, n) / (Math.pow(1 + r, n) - 1));
    }

    @Tool(description = "Get a quote for paying back part of a loan early")
    public String prepaymentQuote(@ToolParam(description = "Loan id") String loanId,
                                  @ToolParam(description = "Amount to pay early, in rupees") double amount) {
        called("prepaymentQuote", loanId, amount);
        return "Paying " + amount + " rupees early on " + loanId + " has no charge";
    }

    @Tool(description = "Check how much a customer can borrow for a home loan")
    public String loanEligibility(@ToolParam(description = "Monthly income in rupees") double monthlyIncome) {
        called("loanEligibility", monthlyIncome);
        return String.format("Up to %.0f rupees", monthlyIncome * 60);
    }

    // ---- Deposits ----

    @Tool(description = "Get the interest rate of a fixed deposit")
    public String fixedDepositRate(@ToolParam(description = "Term in months") int months,
                                   @ToolParam(description = "True for a senior citizen") boolean senior) {
        called("fixedDepositRate", months, senior);
        return (months >= 12 ? 7.10 : 6.50) + (senior ? 0.50 : 0) + " percent a year";
    }

    @Tool(description = "Open a new fixed deposit from an account")
    public String openFixedDeposit(@ToolParam(description = "Account id") String accountId,
                                   @ToolParam(description = "Amount in rupees") double amount,
                                   @ToolParam(description = "Term in months") int months) {
        called("openFixedDeposit", accountId, amount, months);
        return "Fixed deposit FD-7741 opened";
    }

    @Tool(description = "Calculate the maturity amount of a recurring deposit")
    public String recurringDepositMaturity(@ToolParam(description = "Monthly amount in rupees") double monthly,
                                           @ToolParam(description = "Term in months") int months) {
        called("recurringDepositMaturity", monthly, months);
        return String.format("About %.0f rupees", monthly * months * 1.07);
    }

    @Tool(description = "Close a fixed or recurring deposit before maturity")
    public String closeDeposit(@ToolParam(description = "Deposit id, for example FD-7741") String depositId) {
        called("closeDeposit", depositId);
        return depositId + " will be closed and paid into the linked account today";
    }

    // ---- Payments ----

    @Tool(description = "Check the status of a payment by its reference number")
    public String paymentStatus(@ToolParam(description = "Payment reference number") String reference) {
        called("paymentStatus", reference);
        return "Payment " + reference + " was successful";
    }

    @Tool(description = "Add a new payee for transfers")
    public String addPayee(@ToolParam(description = "Payee name") String name,
                           @ToolParam(description = "Payee account number") String account) {
        called("addPayee", name, account);
        return name + " will be active as a payee in 30 minutes";
    }

    @Tool(description = "Schedule a transfer to a payee on a future date")
    public String scheduleTransfer(@ToolParam(description = "Payee name") String payee,
                                   @ToolParam(description = "Amount in rupees") double amount,
                                   @ToolParam(description = "Date, for example 2027-01-05") String date) {
        called("scheduleTransfer", payee, amount, date);
        return "Transfer of " + amount + " rupees to " + payee + " scheduled for " + date;
    }

    @Tool(description = "Get the amount and due date of a bill, such as electricity or mobile")
    public String billDue(@ToolParam(description = "Biller name, for example Electricity") String biller) {
        called("billDue", biller);
        return biller + ": 2,140 rupees due on the 12th";
    }

    // ---- Branches ----

    @Tool(description = "Get the opening hours of the branch in a city")
    public String branchHours(@ToolParam(description = "City, for example Pune") String city) {
        called("branchHours", city);
        return city + " branch: weekdays 9:30 to 16:30, Saturday 9:30 to 13:30, Sunday closed";
    }

    @Tool(description = "Find the nearest cash machine in an area")
    public String nearestAtm(@ToolParam(description = "Area or locality") String area) {
        called("nearestAtm", area);
        return "Nearest cash machine to " + area + ": Station Road, open 24 hours";
    }

    @Tool(description = "Book an appointment at a branch")
    public String bookAppointment(@ToolParam(description = "City") String city,
                                  @ToolParam(description = "Date, for example 2027-01-05") String date) {
        called("bookAppointment", city, date);
        return "Appointment booked at the " + city + " branch on " + date + " at 11:00";
    }

    @Tool(description = "Get the exchange rate of a foreign currency in rupees")
    public String exchangeRate(@ToolParam(description = "Currency code, for example USD") String currency) {
        called("exchangeRate", currency);
        return "1 " + currency + " = 85.40 rupees";
    }
}
