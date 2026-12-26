package com.floorbank.support.filters;

import java.util.List;

import com.floorbank.support.filters.OfferSearchController.OfferHit;

import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CombinedFilterController {

    private final OfferStore offerStore;
    private final FilterExpressionBuilder b = new FilterExpressionBuilder();

    public CombinedFilterController(OfferStore offerStore) {
        this.offerStore = offerStore;
    }

    @GetMapping("/offers/combined/and")
    public List<OfferHit> and(@RequestParam String query, @RequestParam String city,
                              @RequestParam String segment) {
        Filter.Expression filter = b.and(b.eq("city", city), b.eq("segment", segment)).build();
        return search(query, filter);
    }

    @GetMapping("/offers/combined/or")
    public List<OfferHit> or(@RequestParam String query, @RequestParam String city,
                             @RequestParam String otherCity) {
        Filter.Expression filter = b.or(b.eq("city", city), b.eq("city", otherCity)).build();
        return search(query, filter);
    }

    @GetMapping("/offers/combined/group")
    public List<OfferHit> group(@RequestParam String query) {
        Filter.Expression filter = b.and(
                b.group(b.or(b.eq("city", "Pune"), b.eq("city", "Delhi"))),
                b.eq("segment", "senior")).build();
        return search(query, filter);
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
