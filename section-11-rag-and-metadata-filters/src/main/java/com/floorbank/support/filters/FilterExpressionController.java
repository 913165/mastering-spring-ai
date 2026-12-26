package com.floorbank.support.filters;

import java.util.List;
import java.util.Map;

import com.floorbank.support.filters.OfferSearchController.OfferHit;

import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.ai.vectorstore.filter.FilterExpressionTextParser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FilterExpressionController {

    private final OfferStore offerStore;

    public FilterExpressionController(OfferStore offerStore) {
        this.offerStore = offerStore;
    }

    @GetMapping("/offers/filter/text")
    public List<OfferHit> text(@RequestParam String query, @RequestParam String filter) {
        return search(SearchRequest.builder()
                .query(query)
                .topK(3)
                .filterExpression(filter)
                .build());
    }

    @GetMapping("/offers/filter/builder")
    public List<OfferHit> builder(@RequestParam String query, @RequestParam String city) {
        Filter.Expression filter = new FilterExpressionBuilder().eq("city", city).build();

        return search(SearchRequest.builder()
                .query(query)
                .topK(3)
                .filterExpression(filter)
                .build());
    }

    @GetMapping("/offers/filter/compare")
    public Map<String, Object> compare() {
        Filter.Expression fromText = new FilterExpressionTextParser().parse("city == 'Pune'");
        Filter.Expression fromBuilder = new FilterExpressionBuilder().eq("city", "Pune").build();

        return Map.of("fromText", fromText.toString(),
                "fromBuilder", fromBuilder.toString(),
                "same", fromText.equals(fromBuilder));
    }

    private List<OfferHit> search(SearchRequest request) {
        return offerStore.get().similaritySearch(request).stream()
                .map(OfferHit::from)
                .toList();
    }
}
