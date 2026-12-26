package com.floorbank.support.etl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.DefaultContentFormatter;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentTransformer;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.model.transformer.KeywordMetadataEnricher;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.ContentFormatTransformer;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EnrichedIngestController {

    private static final Map<String, String> PRODUCTS = Map.of(
            "fee-schedule.txt", "savings account",
            "home-loans.txt", "home loan",
            "debit-cards.txt", "debit card");

    private final PgVectorStore enrichedStore;
    private final OpenAiChatModel chatModel;
    private final ResourcePatternResolver resolver;

    public EnrichedIngestController(VectorStore vectorStore, EmbeddingModel embeddingModel,
                                    OpenAiChatModel chatModel, ResourcePatternResolver resolver) {
        JdbcTemplate jdbcTemplate = vectorStore.<JdbcTemplate>getNativeClient().orElseThrow();
        this.enrichedStore = PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName("enriched_chunks")
                .dimensions(1536)
                .initializeSchema(true)
                .build();
        this.enrichedStore.afterPropertiesSet();
        this.chatModel = chatModel;
        this.resolver = resolver;
    }

    @GetMapping("/etl/enriched/ingest")
    public List<Enriched> ingest() throws IOException {
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(100)
                .withMinChunkSizeChars(100)
                .build();

        DocumentTransformer addProduct = documents -> {
            documents.forEach(d -> d.getMetadata().put("product", PRODUCTS.get(d.getMetadata().get("source"))));
            return documents;
        };

        KeywordMetadataEnricher keywords = KeywordMetadataEnricher.builder(chatModel)
                .keywordCount(3)
                .build();

        ContentFormatTransformer embedOnlyUseful = new ContentFormatTransformer(DefaultContentFormatter.builder()
                .withExcludedEmbedMetadataKeys("source", "charset", "chunk_index", "total_chunks",
                        "parent_document_id")
                .build());

        List<Document> all = new ArrayList<>();
        for (Resource file : resolver.getResources("classpath:docs/*.txt")) {
            enrichedStore.delete(new FilterExpressionBuilder().eq("source", file.getFilename()).build());

            List<Document> chunks = splitter.transform(new TextReader(file).read());
            chunks = embedOnlyUseful.transform(keywords.transform(addProduct.transform(chunks)));
            enrichedStore.write(chunks);
            all.addAll(chunks);
        }

        return all.stream()
                .map(d -> new Enriched(d.getMetadata().get("product"), d.getMetadata().get("excerpt_keywords"),
                        d.getFormattedContent(MetadataMode.EMBED)))
                .toList();
    }

    @GetMapping("/etl/enriched/search")
    public List<Hit> search(@RequestParam String query) {
        return enrichedStore.similaritySearch(SearchRequest.builder().query(query).topK(2).build())
                .stream()
                .map(d -> new Hit(d.getMetadata().get("product"), Math.round(d.getScore() * 1000) / 1000.0,
                        d.getText()))
                .toList();
    }

    public record Enriched(Object product, Object keywords, String embeddedText) {
    }

    public record Hit(Object product, double score, String text) {
    }
}
