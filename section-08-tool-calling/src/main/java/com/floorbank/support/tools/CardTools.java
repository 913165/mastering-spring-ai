package com.floorbank.support.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CardTools {

    private static final Logger log = LoggerFactory.getLogger(CardTools.class);

    public record Card(String cardId, String customer, String type, String lastFour, String status) {
    }

    private final Map<String, Card> cards = new ConcurrentHashMap<>(Map.of(
            "C-301", new Card("C-301", "Olivia Bennett", "debit", "4417", "ACTIVE"),
            "C-302", new Card("C-302", "Olivia Bennett", "credit", "9025", "ACTIVE"),
            "C-401", new Card("C-401", "Ravi Kulkarni", "debit", "6630", "ACTIVE")));

    @Tool(description = "List the cards of a Floor Bank customer, with each card's id, type, last four digits and status")
    public List<Card> listCards(@ToolParam(description = "The customer's full name") String customer) {
        log.info("Tool called: listCards({})", customer);
        return cards.values().stream()
                .filter(card -> card.customer().equalsIgnoreCase(customer))
                .sorted(Comparator.comparing(Card::cardId))
                .toList();
    }

    @Tool(description = "Block a card so it can no longer be used. Use the card id from listCards")
    public String blockCard(
            @ToolParam(description = "The card id, for example C-301") String cardId,
            @ToolParam(description = "Why the card is blocked, for example lost or stolen") String reason) {
        log.info("Tool called: blockCard({}, {})", cardId, reason);
        Card card = cards.get(cardId);
        if (card == null) {
            return "No card with id " + cardId;
        }
        cards.put(cardId, new Card(card.cardId(), card.customer(), card.type(), card.lastFour(), "BLOCKED"));
        return "Card " + cardId + " ending " + card.lastFour() + " is now blocked. Reason: " + reason;
    }
}
