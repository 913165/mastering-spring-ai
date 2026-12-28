package com.floorbank.local;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ModelRunnerController {

    private final ChatClient chatClient;

    public ModelRunnerController() {
        // Docker Model Runner speaks the OpenAI API, so the OpenAI model class can talk to it
        OpenAiChatModel modelRunner = OpenAiChatModel.builder()
                .options(OpenAiChatOptions.builder()
                        .baseUrl("http://localhost:12434/engines/v1")
                        .apiKey("not-needed")          // a local runner needs no real key
                        .model("ai/smollm2")
                        .build())
                .build();

        this.chatClient = ChatClient.builder(modelRunner)
                .defaultSystem("You are the Floor Bank support assistant in India. Amounts are in rupees. "
                        + "Answer in at most two sentences.")
                .build();
    }

    @GetMapping("/runner/ask")
    public Answer ask(@RequestParam String customer, @RequestParam String question) {
        long start = System.currentTimeMillis();
        String answer = chatClient.prompt().user(question).call().content();
        return new Answer(customer, "ai/smollm2 on Docker Model Runner", System.currentTimeMillis() - start, answer);
    }

    public record Answer(String customer, String model, long elapsedMs, String answer) {
    }
}
