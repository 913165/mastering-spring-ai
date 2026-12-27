package com.floorbank.support.deterministic;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.IntStream;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ComplaintTaggerController {

    private static final String RULES = """
            Tag a Floor Bank customer complaint with exactly one tag.
            FRAUD: a payment the customer did not make, or a stolen card or phone.
            CARD_ISSUE: a card that is lost, damaged, blocked or not working.
            CHARGES: a fee, interest or charge the customer disputes.
            OTHER: anything else.""";

    private final ChatClient chatClient;

    public ComplaintTaggerController(OpenAiChatModel chatModel) {
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem(RULES)
                .defaultOptions(OpenAiChatOptions.builder()
                        .reasoningEffort("none")
                        .temperature(0.0))
                .build();
    }

    @GetMapping("/complaints/tag")
    public Tagged tag(@RequestParam String customer, @RequestParam String complaint) {
        List<ComplaintTag> tags = IntStream.range(0, 5)
                .mapToObj(i -> chatClient.prompt()
                        .user(complaint)
                        .call()
                        .entity(ComplaintTag.class))
                .toList();
        ComplaintTag tag = tags.get(0);
        return new Tagged(customer, complaint, new LinkedHashSet<>(tags).size(), tags, nextStep(tag));
    }

    // The decision is plain Java: the same tag always leads to the same action
    static String nextStep(ComplaintTag tag) {
        return switch (tag) {
            case FRAUD -> "Block the card and call the customer within 1 hour";
            case CARD_ISSUE -> "Send a replacement card within 5 working days";
            case CHARGES -> "Send to the fees desk for review";
            case OTHER -> "Reply from the general support queue";
        };
    }

    public record Tagged(String customer, String complaint, int distinctTags,
                         List<ComplaintTag> tags, String nextStep) {
    }
}
