package com.floorbank.support.audio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.audio.tts.TextToSpeechResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class SpokenReplyController {

    private static final Path FOLDER = Path.of("generated-audio");
    private static final int MAX_CHARACTERS = 300;

    private static final Map<String, String> REPLIES = Map.of(
            "bill-payment", "Hello %s, this is Floor Bank. We checked your bill payment. "
                    + "It reached the electricity board this morning, and the receipt is now in your app. "
                    + "Thank you for waiting.",
            "debit-card", "Hello %s, this is Floor Bank. Your new debit card was posted on Monday, "
                    + "and it should reach you within three working days.");

    private final TextToSpeechModel speechModel;

    public SpokenReplyController(TextToSpeechModel speechModel) {
        this.speechModel = speechModel;
    }

    @GetMapping(value = "/speech/say", produces = "audio/mpeg")
    public byte[] say(@RequestParam String text) {
        if (text.isBlank() || text.length() > MAX_CHARACTERS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Text must be 1 to 300 characters");
        }
        return speechModel.call(text);
    }

    @GetMapping("/speech/reply")
    public SpokenReply reply(@RequestParam String name, @RequestParam String topic) throws IOException {
        String template = REPLIES.get(topic);
        if (template == null || !name.matches("[A-Za-z ]{1,40}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown topic or invalid name");
        }
        String text = template.formatted(name);

        long start = System.currentTimeMillis();
        TextToSpeechResponse response = speechModel.call(new TextToSpeechPrompt(text));
        long millis = System.currentTimeMillis() - start;

        byte[] mp3 = response.getResult().getOutput();
        Files.createDirectories(FOLDER);
        String file = "reply-" + System.currentTimeMillis() + ".mp3";
        Files.write(FOLDER.resolve(file), mp3);

        return new SpokenReply(file, text.length(), mp3.length / 1024, millis, text);
    }

    @GetMapping(value = "/speech/file/{name}", produces = "audio/mpeg")
    public byte[] file(@PathVariable String name) throws IOException {
        if (!name.matches("reply-\\d+\\.mp3")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown file");
        }
        return Files.readAllBytes(FOLDER.resolve(name));
    }

    public record SpokenReply(String file, int characters, long kilobytes, long millis, String text) {
    }
}
