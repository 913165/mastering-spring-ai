package com.floorbank.support.filters;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.floorbank.support.filters.OfferSearchController.OfferHit;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RangeListController {

    private final OfferStore offerStore;
    private final FilterExpressionBuilder b = new FilterExpressionBuilder();

    public RangeListController(OfferStore offerStore) {
        this.offerStore = offerStore;
    }

    @GetMapping("/offers/range")
    public List<OfferHit> range(@RequestParam String query, @RequestParam double minRate,
                                @RequestParam double maxRate) {
        return search(query, b.and(b.gte("rate", minRate), b.lte("rate", maxRate)).build());
    }

    @GetMapping("/offers/list")
    public List<OfferHit> list(@RequestParam String query, @RequestParam List<String> cities,
                               @RequestParam String notSegment) {
        return search(query, b.and(b.in("city", cities.toArray()), b.not(b.eq("segment", notSegment))).build());
    }

    @GetMapping("/offers/festive/load")
    public String loadFestive() {
        List<Document> festive = List.of(
                festive("FX-PUN", "gold loan", "Pune", 8.9, "Festive gold loan with no processing fee."),
                festive("FX-DEL", "personal loan", "Delhi", 10.5, "Festive personal loan at a lower rate."));
        offerStore.get().add(festive);
        return "Loaded " + festive.size() + " festive offers";
    }

    @GetMapping("/offers/festive")
    public List<OfferHit> festiveOnly(@RequestParam String query) {
        return search(query, b.isNotNull("offerEnds").build());
    }

    @GetMapping("/offers/festive/ending")
    public List<OfferHit> endingBefore(@RequestParam String query, @RequestParam String date) {
        return search(query, b.lte("offerEnds", date).build());
    }

    private static Document festive(String code, String product, String city, double rate, String text) {
        return Document.builder()
                .id(UUID.nameUUIDFromBytes(code.getBytes(StandardCharsets.UTF_8)).toString())
                .text(text)
                .metadata(Map.of("code", code, "product", product, "city", city, "segment", "all",
                        "rate", rate, "offerEnds", "2027-01-31"))
                .build();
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
