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
public class RepeatableAnswersController {

    private static final int RUNS = 5;

    private final ChatClient chatClient;

    public RepeatableAnswersController(OpenAiChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    @GetMapping("/repeat/default")
    public Runs withDefaults(@RequestParam String question) {
        List<String> answers = IntStream.range(0, RUNS)
                .mapToObj(i -> chatClient.prompt()
                        .user(question + " Answer in one sentence.")
                        .call()
                        .content())
                .toList();
        return Runs.of(question, "default options", answers);
    }

    @GetMapping("/repeat/steady")
    public Runs withSteadyOptions(@RequestParam String question) {
        List<String> answers = IntStream.range(0, RUNS)
                .mapToObj(i -> chatClient.prompt()
                        .options(OpenAiChatOptions.builder()
                                .reasoningEffort("none")
                                .temperature(0.0))
                        .user(question + " Answer in one sentence.")
                        .call()
                        .content())
                .toList();
        return Runs.of(question, "reasoning effort none, temperature 0", answers);
    }

    public record Runs(String question, String options, int distinctAnswers, List<String> answers) {

        static Runs of(String question, String options, List<String> answers) {
            return new Runs(question, options, new LinkedHashSet<>(answers).size(), answers);
        }
    }
}
