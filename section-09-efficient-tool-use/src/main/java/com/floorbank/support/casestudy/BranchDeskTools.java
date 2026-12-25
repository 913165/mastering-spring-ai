package com.floorbank.support.casestudy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

public class BranchDeskTools {

    private static final Logger log = LoggerFactory.getLogger(BranchDeskTools.class);

    @Tool(description = "Check whether a safe deposit locker is free at a branch, and its yearly rent")
    public String lockerAvailability(@ToolParam(description = "Branch city, for example Pune") String city) {
        log.info("Tool called: lockerAvailability({})", city);
        return city + " branch: 2 medium lockers free, 4,500 rupees a year";
    }

    @Tool(description = "Check the clearing status of a cheque deposited into an account")
    public String chequeStatus(@ToolParam(description = "Cheque number, for example 004512") String chequeNumber) {
        log.info("Tool called: chequeStatus({})", chequeNumber);
        return "Cheque " + chequeNumber + " is in clearing and will be credited tomorrow";
    }

    @Tool(description = "Add or change the nominee of an account")
    public String addNominee(@ToolParam(description = "Account id") String accountId,
                             @ToolParam(description = "Nominee's full name") String nominee,
                             @ToolParam(description = "Relation to the account holder") String relation) {
        log.info("Tool called: addNominee({}, {}, {})", accountId, nominee, relation);
        return nominee + " (" + relation + ") is now the nominee of " + accountId;
    }

    @Tool(description = "Report a suspicious or fraudulent transaction on an account")
    public String reportFraud(@ToolParam(description = "Account id") String accountId,
                              @ToolParam(description = "What happened") String details) {
        log.info("Tool called: reportFraud({}, {})", accountId, details);
        return "Fraud case FR-2291 opened for " + accountId + ". Our team will call within 2 hours";
    }
}
