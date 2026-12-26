package com.floorbank.support.etl;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChunkingController {

    private final EmbeddingModel embeddingModel;

    public ChunkingController(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @GetMapping("/etl/split")
    public List<String> split(@RequestParam(defaultValue = "60") int size,
                              @RequestParam(defaultValue = "0") int overlap,
                              @RequestParam(defaultValue = "350") int minChars) {
        return chunks(size, overlap, minChars).stream()
                .map(Document::getText)
                .toList();
    }

    @GetMapping("/etl/split/find")
    public String find(@RequestParam String query,
                       @RequestParam(defaultValue = "60") int size,
                       @RequestParam(defaultValue = "0") int overlap,
                       @RequestParam(defaultValue = "350") int minChars) {
        SimpleVectorStore store = SimpleVectorStore.builder(embeddingModel).build();
        store.add(chunks(size, overlap, minChars));

        return store.similaritySearch(SearchRequest.builder().query(query).topK(1).build())
                .getFirst()
                .getText();
    }

    private List<Document> chunks(int size, int overlap, int minChars) {
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(size)
                .withChunkOverlap(overlap)
                .withMinChunkSizeChars(minChars)
                .build();
        return splitter.transform(new TextReader("classpath:docs/fee-schedule.txt").read());
    }
}
