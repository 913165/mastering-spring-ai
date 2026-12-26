package com.floorbank.support.filters;

import java.util.List;
import java.util.Set;

import com.floorbank.support.filters.OfferSearchController.OfferHit;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.ai.vectorstore.filter.FilterExpressionTextParser;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class UserFilterController {

    private static final Set<String> CITIES = Set.of("Pune", "Delhi", "Mumbai", "Chennai");
    private static final Set<String> SEGMENTS = Set.of("salaried", "business", "senior", "student");

    private final OfferStore offerStore;
    private final ChatClient chatClient;
    private final FilterExpressionBuilder b = new FilterExpressionBuilder();

    public UserFilterController(OfferStore offerStore, OpenAiChatModel chatModel) {
        this.offerStore = offerStore;
        this.chatClient = ChatClient.create(chatModel);
    }

    @GetMapping("/offers/user/unsafe")
    public List<OfferHit> unsafe(@RequestParam String query, @RequestParam String city) {
        String filter = "city == '" + city + "'";
        return search(query, new FilterExpressionTextParser().parse(filter));
    }

    @GetMapping("/offers/user/safe")
    public List<OfferHit> safe(@RequestParam String query, @RequestParam String city) {
        if (!CITIES.contains(city)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown city: " + city);
        }
        return search(query, b.eq("city", city).build());
    }

    @GetMapping("/offers/user/ask")
    public Answer ask(@RequestParam String question) {
        OfferQuestion parsed = chatClient.prompt()
                .system("""
                        Read the customer's question and pick out the city and the customer segment.
                        City is one of: Pune, Delhi, Mumbai, Chennai.
                        Segment is one of: salaried, business, senior, student.
                        Use null for anything the customer did not say.""")
                .user(question)
                .call()
                .entity(OfferQuestion.class);

        FilterExpressionBuilder.Op filter = null;
        if (parsed.city() != null && CITIES.contains(parsed.city())) {
            filter = b.eq("city", parsed.city());
        }
        if (parsed.segment() != null && SEGMENTS.contains(parsed.segment())) {
            FilterExpressionBuilder.Op segment = b.eq("segment", parsed.segment());
            filter = filter == null ? segment : b.and(filter, segment);
        }
        return new Answer(parsed, search(question, filter == null ? null : filter.build()));
    }

    public record OfferQuestion(String city, String segment) {
    }

    public record Answer(OfferQuestion understood, List<OfferHit> offers) {
    }

    private List<OfferHit> search(String query, Filter.Expression filter) {
        return offerStore.get().similaritySearch(SearchRequest.builder()
                        .query(query)
                        .topK(3)
                        .filterExpression(filter)
                        .build())
                .stream()
                .map(OfferHit::from)
                .toList();
    }
}
