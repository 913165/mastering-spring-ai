package com.floorbank.support.security;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class StaffTools {

    private static final Logger log = LoggerFactory.getLogger(StaffTools.class);

    private final Set<String> frozen = ConcurrentHashMap.newKeySet();

    @Tool(description = "Check whether an account is frozen")
    public String freezeStatus(@ToolParam(description = "Account number") String account) {
        log.info("Tool freezeStatus: {} by {}", account, currentUser());
        return account + (frozen.contains(account) ? " is frozen." : " is not frozen.");
    }

    @Tool(description = "Freeze an account so no money can leave it. Only bank staff may do this.")
    @PreAuthorize("hasRole('STAFF')")
    public String freezeAccount(@ToolParam(description = "Account number") String account,
            @ToolParam(description = "Why the account is frozen") String reason) {
        log.info("Tool freezeAccount: {} by {} ({})", account, currentUser(), reason);
        frozen.add(account);
        return account + " is now frozen.";
    }

    private static String currentUser() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
