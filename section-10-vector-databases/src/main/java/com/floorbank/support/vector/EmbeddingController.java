package com.floorbank.support.vector;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmbeddingController {

    private final EmbeddingModel embeddingModel;

    public EmbeddingController(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @GetMapping("/vector/embed")
    public Embedded embed(@RequestParam String text) {
        EmbeddingResponse response = embeddingModel.embedForResponse(List.of(text));
        float[] vector = response.getResult().getOutput();
        return new Embedded(text, response.getMetadata().getModel(), vector.length,
                Arrays.copyOf(vector, 5), response.getMetadata().getUsage().getPromptTokens());
    }

    @GetMapping("/vector/similarity")
    public Similarity similarity(@RequestParam String a, @RequestParam String b,
                                 @RequestParam(required = false) String model) {
        var options = OpenAiEmbeddingOptions.builder().model(model).build();
        EmbeddingResponse response = embeddingModel.call(new EmbeddingRequest(List.of(a, b), options));
        double score = cosine(response.getResults().get(0).getOutput(), response.getResults().get(1).getOutput());
        return new Similarity(response.getMetadata().getModel(), round(score), round(1 - score));
    }

    @GetMapping("/vector/rank")
    public List<Match> rank(@RequestParam String question) {
        List<String> faqs = List.of(
                "To block a lost or stolen card, open the app and tap Block card.",
                "A 12 month fixed deposit earns 7.1 percent a year.",
                "Branches are open from 9:30 am to 4 pm on weekdays.",
                "Home loan instalments are debited on the 5th of every month.");
        float[] q = embeddingModel.embed(question);
        List<float[]> answers = embeddingModel.embed(faqs);
        return IntStream.range(0, faqs.size())
                .mapToObj(i -> new Match(faqs.get(i), round(cosine(q, answers.get(i)))))
                .sorted(Comparator.comparingDouble(Match::score).reversed())
                .toList();
    }

    static double cosine(float[] x, float[] y) {
        double dot = 0, xx = 0, yy = 0;
        for (int i = 0; i < x.length; i++) {
            dot += x[i] * y[i];
            xx  += x[i] * x[i];
            yy  += y[i] * y[i];
        }
        return dot / (Math.sqrt(xx) * Math.sqrt(yy));
    }

    private static double round(double value) {
        return Math.round(value * 1000) / 1000.0;
    }

    public record Embedded(String text, String model, int dimensions, float[] firstFive, Integer tokens) {}

    public record Similarity(String model, double similarity, double distance) {}

    public record Match(String text, double score) {}
}
