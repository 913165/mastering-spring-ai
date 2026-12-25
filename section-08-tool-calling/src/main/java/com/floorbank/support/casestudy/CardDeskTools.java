package com.floorbank.support.casestudy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CardDeskTools {

    private static final Logger log = LoggerFactory.getLogger(CardDeskTools.class);

    public record Card(String cardId, String customer, String type, String lastFour, String status) {
    }

    private final SessionService sessionService;
    private final Map<String, Card> cards = new ConcurrentHashMap<>(Map.of(
            "C-801", new Card("C-801", "Rohan Verma", "debit", "2291", "ACTIVE"),
            "C-802", new Card("C-802", "Rohan Verma", "credit", "7764", "ACTIVE"),
            "C-901", new Card("C-901", "Lucy Hayes", "debit", "5520", "ACTIVE")));

    public CardDeskTools(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Tool(description = "List the cards of the customer in this conversation, with each card's id, type, last four digits and status")
    public List<Card> listMyCards(ToolContext toolContext) {
        String customer = customerOf(toolContext);
        log.info("Tool called: listMyCards for {}", customer);
        return cards.values().stream()
                .filter(card -> card.customer().equals(customer))
                .sorted(Comparator.comparing(Card::cardId))
                .toList();
    }

    @Tool(description = "Block one of the customer's cards. Use a card id from listMyCards", requiresConfirmation = true)
    public String blockCard(
            @ToolParam(description = "The card id, for example C-801") String cardId,
            @ToolParam(description = "Why the card is blocked, for example lost or stolen") String reason,
            ToolContext toolContext) {
        String customer = customerOf(toolContext);
        log.info("Tool called: blockCard({}, {}) for {}", cardId, reason, customer);
        Card card = cards.get(cardId);
        if (card == null || !card.customer().equals(customer)) {
            throw new IllegalArgumentException("Card " + cardId + " is not one of this customer's cards");
        }
        cards.put(cardId, new Card(card.cardId(), card.customer(), card.type(), card.lastFour(), "BLOCKED"));
        return "Card " + cardId + " ending " + card.lastFour() + " is now blocked. Reason: " + reason;
    }

    private String customerOf(ToolContext toolContext) {
        String sessionId = (String) toolContext.getContext().get(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY);
        return (String) sessionService.findById(sessionId).metadata().get("customer");
    }
}
