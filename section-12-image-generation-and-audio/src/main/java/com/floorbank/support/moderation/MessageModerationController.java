package com.floorbank.support.moderation;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.moderation.CategoryScores;
import org.springframework.ai.moderation.ModerationModel;
import org.springframework.ai.moderation.ModerationPrompt;
import org.springframework.ai.moderation.ModerationResponse;
import org.springframework.ai.moderation.ModerationResult;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class MessageModerationController {

    private static final int MAX_CHARACTERS = 1000;

    private final ModerationModel moderationModel;

    public MessageModerationController(ModerationModel moderationModel) {
        this.moderationModel = moderationModel;
    }

    @GetMapping("/moderation/check")
    public Check check(@RequestParam String message) {
        ModerationResult result = moderate(message);
        return new Check(result.isFlagged(), topScores(result.getCategoryScores()));
    }

    @GetMapping("/moderation/complaint")
    public Routed complaint(@RequestParam String name, @RequestParam String message) {
        ModerationResult result = moderate(message);
        if (result.isFlagged()) {
            return new Routed(name, "safety-team",
                    "Thank you, " + name + ". A senior member of our team will contact you.",
                    topScores(result.getCategoryScores()));
        }
        return new Routed(name, "support-agent",
                "Thank you, " + name + ". Your complaint has been logged.", Map.of());
    }

    private ModerationResult moderate(String message) {
        if (message.isBlank() || message.length() > MAX_CHARACTERS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message must be 1 to 1000 characters");
        }
        ModerationResponse response = moderationModel.call(new ModerationPrompt(message));
        return response.getResult().getOutput().getResults().get(0);
    }

    private Map<String, Double> topScores(CategoryScores scores) {
        Map<String, Double> all = Map.of(
                "harassment", scores.getHarassment(),
                "harassment/threatening", scores.getHarassmentThreatening(),
                "hate", scores.getHate(),
                "violence", scores.getViolence(),
                "self-harm", scores.getSelfHarm(),
                "sexual", scores.getSexual());

        Map<String, Double> top = new LinkedHashMap<>();
        all.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(3)
                .forEach(e -> top.put(e.getKey(), Math.round(e.getValue() * 1000) / 1000.0));
        return top;
    }

    public record Check(boolean flagged, Map<String, Double> topScores) {
    }

    public record Routed(String name, String route, String reply, Map<String, Double> topScores) {
    }
}
