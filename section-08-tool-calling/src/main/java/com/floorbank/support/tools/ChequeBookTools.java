package com.floorbank.support.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class ChequeBookTools {

    private static final Logger log = LoggerFactory.getLogger(ChequeBookTools.class);

    public record ChequeBookRequest(String reference, String customer, int leaves, LocalDate deliveryBy) {
    }

    private final Map<String, ChequeBookRequest> requests = new ConcurrentHashMap<>();
    private final AtomicInteger next = new AtomicInteger(1001);

    @Tool(description = "Place a cheque book request for a customer", returnDirect = true)
    public ChequeBookRequest requestChequeBook(
            @ToolParam(description = "The customer's full name") String customer,
            @ToolParam(description = "Number of leaves: 25 or 50") int leaves) {
        log.info("Tool called: requestChequeBook({}, {})", customer, leaves);
        ChequeBookRequest request = new ChequeBookRequest("CB-" + next.getAndIncrement(), customer, leaves,
                LocalDate.of(2026, 12, 31));
        requests.put(request.reference(), request);
        return request;
    }

    @Tool(description = "Get a cheque book request by its reference, for example CB-1001")
    public ChequeBookRequest chequeBookStatus(@ToolParam(description = "The request reference") String reference) {
        log.info("Tool called: chequeBookStatus({})", reference);
        return requests.get(reference);
    }
}
