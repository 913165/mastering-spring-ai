package com.floorbank.support.security;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class AccountTools {

    private static final Logger log = LoggerFactory.getLogger(AccountTools.class);

    private static final Map<String, Account> ACCOUNTS = Map.of(
            "FB-SAV-2001", new Account("FB-SAV-2001", "priya", "Savings Plus", 48250),
            "FB-FD-2002", new Account("FB-FD-2002", "priya", "Fixed Deposit", 200000),
            "FB-SAV-3005", new Account("FB-SAV-3005", "oliver", "Savings Plus", 91400));

    @Tool(description = "List the account numbers of the signed-in customer")
    public List<String> myAccounts(ToolContext context) {
        String user = user(context);
        log.info("Tool myAccounts for {}", user);
        return ACCOUNTS.values().stream().filter(a -> a.owner().equals(user)).map(Account::number).sorted().toList();
    }

    @Tool(description = "Balance of one account of the signed-in customer, in rupees")
    public String accountBalance(@ToolParam(description = "Account number, for example FB-SAV-2001") String account,
            ToolContext context) {
        String user = user(context);
        log.info("Tool accountBalance: {} for {}", account, user);
        Account found = ACCOUNTS.get(account);
        if (found == null || !found.owner().equals(user)) {
            return "Not allowed: account " + account + " does not belong to " + user + ".";
        }
        return found.product() + " " + found.number() + ": " + found.balance() + " rupees";
    }

    private static String user(ToolContext context) {
        return (String) context.getContext().get("user");
    }

    record Account(String number, String owner, String product, long balance) {}
}
