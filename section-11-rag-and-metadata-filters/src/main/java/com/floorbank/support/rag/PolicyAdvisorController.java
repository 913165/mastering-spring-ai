package com.floorbank.support.rag;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PolicyAdvisorController {

    private static final PromptTemplate HELP_DESK_TEMPLATE = new PromptTemplate("""
            {query}

            You are the Floor Bank help desk. Answer in two sentences at most,
            using only the policy text between the lines.
            If the policy text is empty or doesn't answer the question,
            say that you can only help with Floor Bank policies.
            ---------------------
            {question_answer_context}
            ---------------------
            """);

    private final ChatClient chatClient;
    private final ChatClient helpDeskClient;

    public PolicyAdvisorController(OpenAiChatModel chatModel, VectorStore vectorStore,
                                   EmbeddingModel embeddingModel) {
        JdbcTemplate jdbcTemplate = vectorStore.<JdbcTemplate>getNativeClient().orElseThrow();
        PgVectorStore policyChunks = PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName("policy_chunks")
                .dimensions(1536)
                .build();
        policyChunks.afterPropertiesSet();

        this.chatClient = ChatClient.builder(chatModel)
                .defaultAdvisors(QuestionAnswerAdvisor.builder(policyChunks)
                        .searchRequest(SearchRequest.builder().topK(2).build())
                        .build())
                .build();

        this.helpDeskClient = ChatClient.builder(chatModel)
                .defaultAdvisors(QuestionAnswerAdvisor.builder(policyChunks)
                        .searchRequest(SearchRequest.builder().topK(2).similarityThreshold(0.8).build())
                        .promptTemplate(HELP_DESK_TEMPLATE)
                        .build())
                .build();
    }

    @GetMapping("/rag/advisor")
    public AdvisorAnswer advisor(@RequestParam String question) {
        return ask(chatClient, question);
    }

    @GetMapping("/rag/advisor/helpdesk")
    public AdvisorAnswer helpDesk(@RequestParam String question) {
        return ask(helpDeskClient, question);
    }

    @SuppressWarnings("unchecked")
    private AdvisorAnswer ask(ChatClient client, String question) {
        ChatClientResponse response = client.prompt()
                .user(question)
                .call()
                .chatClientResponse();

        List<Document> documents = (List<Document>) response.context()
                .getOrDefault(QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS, List.of());
        List<Source> sources = documents.stream()
                .map(document -> new Source((String) document.getMetadata().get("source"),
                        Math.round(document.getScore() * 1000) / 1000.0))
                .toList();

        String answer = response.chatResponse().getResult().getOutput().getText();
        return new AdvisorAnswer(answer, sources);
    }

    public record Source(String file, double score) {
    }

    public record AdvisorAnswer(String answer, List<Source> sources) {
    }
}
