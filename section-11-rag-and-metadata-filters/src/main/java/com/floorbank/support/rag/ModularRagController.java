package com.floorbank.support.rag;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.TranslationQueryTransformer;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ModularRagController {

    private final ChatClient chatClient;
    private final Advisor naiveRag;
    private final Advisor advancedRag;

    public ModularRagController(OpenAiChatModel chatModel, VectorStore vectorStore,
                                EmbeddingModel embeddingModel) {
        JdbcTemplate jdbcTemplate = vectorStore.<JdbcTemplate>getNativeClient().orElseThrow();
        PgVectorStore policyChunks = PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName("policy_chunks")
                .dimensions(1536)
                .build();
        policyChunks.afterPropertiesSet();
        this.chatClient = ChatClient.create(chatModel);

        DocumentRetriever retriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(policyChunks)
                .topK(2)
                .similarityThreshold(0.75)
                .build();

        this.naiveRag = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(retriever)
                .build();

        this.advancedRag = RetrievalAugmentationAdvisor.builder()
                .queryTransformers(
                        TranslationQueryTransformer.builder()
                                .chatClientBuilder(ChatClient.builder(chatModel))
                                .targetLanguage("english")
                                .build(),
                        RewriteQueryTransformer.builder()
                                .chatClientBuilder(ChatClient.builder(chatModel))
                                .build())
                .documentRetriever(retriever)
                .build();
    }

    @GetMapping("/rag/modular/naive")
    public RagResult naive(@RequestParam String question) {
        return ask(naiveRag, question);
    }

    @GetMapping("/rag/modular/advanced")
    public RagResult advanced(@RequestParam String question) {
        return ask(advancedRag, question);
    }

    @SuppressWarnings("unchecked")
    private RagResult ask(Advisor rag, String question) {
        ChatClientResponse response = chatClient.prompt()
                .advisors(rag)
                .user(question)
                .call()
                .chatClientResponse();

        List<Document> documents = (List<Document>) response.context()
                .getOrDefault(RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT, List.of());
        List<Source> sources = documents.stream()
                .map(document -> new Source((String) document.getMetadata().get("source"),
                        Math.round(document.getScore() * 1000) / 1000.0))
                .toList();

        String answer = response.chatResponse().getResult().getOutput().getText();
        return new RagResult(answer, sources);
    }

    public record Source(String file, double score) {
    }

    public record RagResult(String answer, List<Source> sources) {
    }
}
