package com.floorbank.support.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.math.BigDecimal;
import java.util.Map;

public class AccountTools {

    private static final Logger log = LoggerFactory.getLogger(AccountTools.class);

    record Account(String holder, BigDecimal balance) {
    }

    private final Map<String, Account> accounts = Map.of(
            "FB-1042", new Account("Sunita Rao", new BigDecimal("48250.75")),
            "FB-2087", new Account("James Porter", new BigDecimal("1310.00")));

    public record Balance(String accountNumber, String holder, BigDecimal balanceInRupees) {
    }

    @Tool(description = "Get the current balance, in rupees, of a Floor Bank savings account")
    public Balance getBalance(
            @ToolParam(description = "The account number, for example FB-1042") String accountNumber) {
        log.info("Tool called: getBalance({})", accountNumber);
        Account account = accounts.get(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException("No account with number " + accountNumber);
        }
        return new Balance(accountNumber, account.holder(), account.balance());
    }
}
