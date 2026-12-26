package com.floorbank.support.filters;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.floorbank.support.filters.OfferCatalog.Offer;

import org.springframework.ai.document.DefaultContentFormatter;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OfferSearchController {

    private static final DefaultContentFormatter TEXT_ONLY = DefaultContentFormatter.builder()
            .withTextTemplate("{content}")
            .build();

    private final OfferStore offerStore;

    public OfferSearchController(OfferStore offerStore) {
        this.offerStore = offerStore;
    }

    @GetMapping("/offers/load")
    public String load() {
        List<Document> documents = OfferCatalog.OFFERS.stream()
                .map(OfferSearchController::toDocument)
                .toList();
        offerStore.get().add(documents);
        return "Loaded " + documents.size() + " offers";
    }

    private static Document toDocument(Offer offer) {
        Document document = Document.builder()
                .id(UUID.nameUUIDFromBytes(offer.code().getBytes(StandardCharsets.UTF_8)).toString())
                .text(offer.text())
                .metadata(Map.of("code", offer.code(), "product", offer.product(), "city", offer.city(),
                        "segment", offer.segment(), "rate", offer.rate(), "minAmount", offer.minAmount(),
                        "tenureMonths", offer.tenureMonths(), "launchYear", offer.launchYear()))
                .build();
        document.setContentFormatter(TEXT_ONLY);
        return document;
    }

    @GetMapping("/offers/search")
    public List<OfferHit> search(@RequestParam String query) {
        return offerStore.get().similaritySearch(SearchRequest.builder().query(query).topK(3).build())
                .stream()
                .map(OfferHit::from)
                .toList();
    }

    public record OfferHit(Object code, Object product, Object city, Object segment, Object rate, double score) {

        static OfferHit from(Document d) {
            Map<String, Object> m = d.getMetadata();
            return new OfferHit(m.get("code"), m.get("product"), m.get("city"), m.get("segment"), m.get("rate"),
                    Math.round(d.getScore() * 1000) / 1000.0);
        }
    }
}
