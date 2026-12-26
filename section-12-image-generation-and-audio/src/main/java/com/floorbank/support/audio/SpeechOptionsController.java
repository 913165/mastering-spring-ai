package com.floorbank.support.audio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class SpeechOptionsController {

    private static final Path FOLDER = Path.of("generated-audio");
    private static final Set<String> VOICES = Set.of("alloy", "coral", "onyx", "nova", "sage");
    private static final String STYLE = "Speak warmly and calmly, like a helpful bank adviser.";
    private static final String TEXT = "Hello %s, this is Floor Bank. Your fixed deposit of one lakh rupees "
            + "matures on the fifteenth of January. Reply to this message if you would like to renew it.";

    private final TextToSpeechModel speechModel;

    public SpeechOptionsController(TextToSpeechModel speechModel) {
        this.speechModel = speechModel;
    }

    @GetMapping("/speech/voice")
    public VoiceResult voice(@RequestParam String name, @RequestParam(defaultValue = "alloy") String voice,
            @RequestParam(defaultValue = "1.0") double speed) throws IOException {
        if (!VOICES.contains(voice) || speed < 0.75 || speed > 1.25) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown voice or speed out of range");
        }
        OpenAiAudioSpeechOptions options = OpenAiAudioSpeechOptions.builder()
                .voice(voice)
                .speed(speed)
                .instructions(STYLE)
                .responseFormat("mp3")
                .build();

        long start = System.currentTimeMillis();
        byte[] mp3 = speechModel.call(new TextToSpeechPrompt(text(name), options)).getResult().getOutput();
        long millis = System.currentTimeMillis() - start;

        Files.createDirectories(FOLDER);
        String file = "reply-" + System.currentTimeMillis() + ".mp3";
        Files.write(FOLDER.resolve(file), mp3);
        return new VoiceResult(file, voice, speed, mp3.length / 1024, millis);
    }

    @GetMapping("/speech/formats")
    public List<FormatResult> formats(@RequestParam String name) {
        List<FormatResult> results = new ArrayList<>();
        for (String format : List.of("mp3", "opus", "wav")) {
            OpenAiAudioSpeechOptions options = OpenAiAudioSpeechOptions.builder()
                    .responseFormat(format)
                    .build();
            byte[] audio = speechModel.call(new TextToSpeechPrompt(text(name), options)).getResult().getOutput();
            results.add(new FormatResult(format, audio.length / 1024));
        }
        return results;
    }

    @GetMapping("/speech/stream-timing")
    public StreamTiming streamTiming(@RequestParam String name) {
        AtomicLong firstChunk = new AtomicLong();
        AtomicInteger chunks = new AtomicInteger();
        AtomicLong bytes = new AtomicLong();

        long start = System.currentTimeMillis();
        speechModel.stream(new TextToSpeechPrompt(text(name)))
                .map(response -> response.getResult().getOutput())
                .doOnNext(chunk -> {
                    firstChunk.compareAndSet(0, System.currentTimeMillis() - start);
                    chunks.incrementAndGet();
                    bytes.addAndGet(chunk.length);
                })
                .blockLast();
        long total = System.currentTimeMillis() - start;

        return new StreamTiming(firstChunk.get(), total, chunks.get(), bytes.get() / 1024);
    }

    private String text(String name) {
        if (!name.matches("[A-Za-z ]{1,40}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid name");
        }
        return TEXT.formatted(name);
    }

    public record VoiceResult(String file, String voice, double speed, long kilobytes, long millis) {
    }

    public record FormatResult(String format, long kilobytes) {
    }

    public record StreamTiming(long firstChunkMillis, long totalMillis, int chunks, long kilobytes) {
    }
}
