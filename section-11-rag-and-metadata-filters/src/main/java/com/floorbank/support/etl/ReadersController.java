package com.floorbank.support.etl;

import java.util.List;
import java.util.Map;

import org.springframework.ai.reader.JsonReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReadersController {

    @GetMapping("/readers/pdf")
    public List<Page> pdf() {
        PagePdfDocumentReader reader = new PagePdfDocumentReader("classpath:docs/card-terms.pdf");

        return reader.read().stream()
                .map(d -> new Page(d.getMetadata().get("page_number"), d.getMetadata().get("file_name"),
                        d.getText().replaceAll("\\s+", " ").strip()))
                .toList();
    }

    @GetMapping("/readers/json")
    public List<Offer> json() {
        JsonReader reader = new JsonReader(new ClassPathResource("docs/loan-offers.json"),
                offer -> Map.of("code", offer.get("code"), "city", offer.get("city"), "rate", offer.get("rate")),
                "product", "description");

        return reader.get("/offers").stream()
                .map(d -> new Offer(d.getText(), d.getMetadata()))
                .toList();
    }

    public record Page(Object page, Object file, String text) {
    }

    public record Offer(String text, Map<String, Object> metadata) {
    }
}
