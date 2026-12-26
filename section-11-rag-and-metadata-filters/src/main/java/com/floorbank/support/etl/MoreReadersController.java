package com.floorbank.support.etl;

import java.util.List;
import java.util.Map;

import org.springframework.ai.reader.jsoup.JsoupDocumentReader;
import org.springframework.ai.reader.jsoup.config.JsoupDocumentReaderConfig;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MoreReadersController {

    @GetMapping("/readers/markdown")
    public List<Item> markdown() {
        MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                .withAdditionalMetadata("source", "branch-guide.md")
                .build();
        MarkdownDocumentReader reader = new MarkdownDocumentReader("classpath:docs/branch-guide.md", config);

        return reader.read().stream()
                .map(d -> new Item(d.getText(), d.getMetadata()))
                .toList();
    }

    @GetMapping("/readers/office")
    public List<Item> office() {
        return List.of("classpath:docs/nri-accounts.docx", "classpath:docs/gold-loan-offer.pptx").stream()
                .flatMap(file -> new TikaDocumentReader(file).read().stream())
                .map(d -> new Item(d.getText().replaceAll("\\s+", " ").strip(), d.getMetadata()))
                .toList();
    }

    @GetMapping("/readers/html")
    public List<Item> html() {
        JsoupDocumentReaderConfig config = JsoupDocumentReaderConfig.builder()
                .selector("article.faq")
                .groupByElement(true)
                .build();
        JsoupDocumentReader reader = new JsoupDocumentReader("classpath:docs/faq.html", config);

        return reader.read().stream()
                .map(d -> new Item(d.getText(), d.getMetadata()))
                .toList();
    }

    public record Item(String text, Map<String, Object> metadata) {
    }
}
