package com.floorbank.support.evaluation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.evaluation.FactCheckingEvaluator;
import org.springframework.ai.chat.evaluation.RelevancyEvaluator;
import org.springframework.ai.document.Document;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
class PolicyAnswerEvaluationTest {

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("pgvector/pgvector:pg17-bookworm");

    static PgVectorStore policyStore;
    static ChatClient assistant;
    static RelevancyEvaluator relevancy;
    static FactCheckingEvaluator factCheck;
    static ScoringEvaluator scoring;

    @BeforeAll
    static void setUp() throws IOException {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        policyStore = PgVectorStore.builder(new JdbcTemplate(dataSource), OpenAiEmbeddingModel.builder().build())
                .dimensions(1536)
                .initializeSchema(true)
                .build();
        policyStore.afterPropertiesSet();

        String rules = new ClassPathResource("docs/debit-cards.txt").getContentAsString(StandardCharsets.UTF_8);
        policyStore.add(Arrays.stream(rules.split("\\R\\R")).map(Document::new).toList());

        OpenAiChatModel chatModel = OpenAiChatModel.builder().build();
        assistant = ChatClient.create(chatModel);
        ChatClient.Builder judge = ChatClient.builder(chatModel);
        relevancy = RelevancyEvaluator.builder().chatClientBuilder(judge).build();
        factCheck = FactCheckingEvaluator.builder(judge).build();
        scoring = new ScoringEvaluator(judge, 4);
    }

    @Test
    @DisplayName("Meera: lost card answer is relevant and supported")
    void lostCardAnswerPasses() {
        EvaluationRequest request = askAssistant("I lost my debit card. What should I do, and am I liable?");

        assertThat(relevancy.evaluate(request).isPass()).isTrue();
        assertThat(factCheck.evaluate(request).isPass()).isTrue();
    }

    @Test
    @DisplayName("George: wrong platinum limit fails the fact check")
    void wrongLimitFails() {
        String question = "What is the daily cash withdrawal limit on a platinum card?";
        EvaluationRequest request = new EvaluationRequest(question, retrieve(question),
                "The daily cash withdrawal limit on a platinum card is 5 lakh rupees.");

        assertThat(factCheck.evaluate(request).isPass()).isFalse();
    }

    @Test
    @DisplayName("Meera: travel answer scores four or more")
    void travelAnswerScoresWell() {
        EvaluationRequest request = askAssistant("Can I use my debit card when I travel abroad?");

        EvaluationResponse result = scoring.evaluate(request);
        System.out.println("Score " + result.getScore() + ": " + result.getFeedback());
        assertThat(result.isPass()).as(result.getFeedback()).isTrue();
    }

    private EvaluationRequest askAssistant(String question) {
        List<Document> chunks = retrieve(question);
        String answer = assistant.prompt()
                .system("Answer using only this Floor Bank policy text, in one sentence:\n" + text(chunks))
                .user(question)
                .call()
                .content();
        System.out.println(question + "\n  -> " + answer);
        return new EvaluationRequest(question, chunks, answer);
    }

    private List<Document> retrieve(String question) {
        return policyStore.similaritySearch(SearchRequest.builder().query(question).topK(3).build());
    }

    private String text(List<Document> chunks) {
        return chunks.stream().map(Document::getText).collect(Collectors.joining("\n\n"));
    }
}
