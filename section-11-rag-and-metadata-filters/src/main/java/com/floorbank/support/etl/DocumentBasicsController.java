package com.floorbank.support.etl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentReader;
import org.springframework.ai.document.DocumentTransformer;
import org.springframework.ai.document.DocumentWriter;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DocumentBasicsController {

    @GetMapping("/etl/document")
    public DocumentView document(@RequestParam String text,
                                 @RequestParam String product,
                                 @RequestParam String city) {
        Document document = Document.builder()
                .text(text)
                .metadata("product", product)
                .metadata("city", city)
                .build();

        return new DocumentView(document.getId(), document.getText(), document.getMetadata(),
                document.getFormattedContent(MetadataMode.EMBED));
    }

    @GetMapping("/etl/pipeline")
    public List<Chunk> pipeline() {
        DocumentReader reader = new TextReader("classpath:docs/fee-schedule.txt");
        DocumentTransformer splitter = TokenTextSplitter.builder().withChunkSize(60).build();
        List<Document> stored = new ArrayList<>();
        DocumentWriter writer = stored::addAll;

        writer.write(splitter.transform(reader.read()));

        return stored.stream()
                .map(d -> new Chunk(d.getMetadata().get("chunk_index"), d.getMetadata().get("total_chunks"),
                        d.getMetadata().get("source"), d.getText()))
                .toList();
    }

    public record DocumentView(String id, String text, Map<String, Object> metadata, String embeddedText) {
    }

    public record Chunk(Object index, Object total, Object source, String text) {
    }
}
