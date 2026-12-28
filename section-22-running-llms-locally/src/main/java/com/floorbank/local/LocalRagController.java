package com.floorbank.local;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LocalRagController {

    private final ChatClient chatClient;

    public LocalRagController(ChatClient.Builder builder, EmbeddingModel embeddingModel) {
        // mxbai-embed-large turns each note into a vector, on this machine
        SimpleVectorStore notes = SimpleVectorStore.builder(embeddingModel).build();
        notes.add(List.of(
                note("pin-reset", "To reset a debit card PIN, open the Floor Bank app, go to Cards, then Reset PIN, "
                        + "and confirm with the one-time code sent to your registered mobile. You can also set a new PIN at any Floor Bank ATM."),
                note("lost-card", "If a card is lost or stolen, block it at once in the Floor Bank app under Cards, then Block card, "
                        + "or call the 24x7 helpline printed on the back of the card."),
                note("failed-payment", "If money is debited but the payee did not receive it, the amount is reversed automatically "
                        + "within 5 working days. If it is not, raise a dispute in the app under Payments, then Help."),
                note("mobile-update", "A registered mobile number can only be changed at a Floor Bank branch, with an Aadhaar card "
                        + "or passport. The change takes 2 working days.")));

        this.chatClient = builder
                .defaultSystem("You are the Floor Bank support assistant. Answer in at most two sentences, using only the context.")
                .defaultAdvisors(QuestionAnswerAdvisor.builder(notes)
                        .searchRequest(SearchRequest.builder().topK(1).build())
                        .build())
                .build();
    }

    private static Document note(String source, String text) {
        return new Document(text, Map.of("source", source));
    }

    @GetMapping("/local/rag")
    public Answer ask(@RequestParam String customer, @RequestParam String question) {
        long start = System.currentTimeMillis();
        ChatClientResponse response = chatClient.prompt().user(question).call().chatClientResponse();
        List<Document> used = (List<Document>) response.context().get(QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS);
        List<String> sources = used.stream().map(d -> (String) d.getMetadata().get("source")).toList();
        return new Answer(customer, sources, System.currentTimeMillis() - start,
                response.chatResponse().getResult().getOutput().getText());
    }

    public record Answer(String customer, List<String> sources, long elapsedMs, String answer) {
    }
}
