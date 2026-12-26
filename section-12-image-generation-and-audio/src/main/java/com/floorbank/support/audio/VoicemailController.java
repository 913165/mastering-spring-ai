package com.floorbank.support.audio;

import java.io.IOException;
import java.util.Set;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class VoicemailController {

    private static final Set<String> VOICEMAILS = Set.of("priya-bill-payment", "oliver-debit-card");

    private final TranscriptionModel transcriptionModel;

    public VoicemailController(TranscriptionModel transcriptionModel) {
        this.transcriptionModel = transcriptionModel;
    }

    @GetMapping("/voicemail/text")
    public String text(@RequestParam String voicemail) {
        return transcriptionModel.transcribe(load(voicemail));
    }

    @GetMapping("/voicemail/transcribe")
    public Transcript transcribe(@RequestParam String voicemail) throws IOException {
        Resource audio = load(voicemail);

        long start = System.currentTimeMillis();
        AudioTranscriptionResponse response = transcriptionModel.call(new AudioTranscriptionPrompt(audio));
        long millis = System.currentTimeMillis() - start;

        String text = response.getResult().getOutput();
        return new Transcript(voicemail, audio.contentLength() / 1024, text.split("\\s+").length, millis, text);
    }

    private Resource load(String voicemail) {
        if (!VOICEMAILS.contains(voicemail)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown voicemail");
        }
        return new ClassPathResource("static/voicemails/" + voicemail + ".mp3");
    }

    public record Transcript(String voicemail, long kilobytes, int words, long millis, String text) {
    }
}
