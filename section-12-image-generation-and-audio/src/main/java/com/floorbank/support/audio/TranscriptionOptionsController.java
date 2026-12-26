package com.floorbank.support.audio;

import java.util.List;
import java.util.Set;

import com.openai.models.audio.AudioResponseFormat;
import com.openai.models.audio.transcriptions.TranscriptionCreateParams;
import com.openai.models.audio.transcriptions.TranscriptionSegment;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.ai.openai.metadata.OpenAiAudioTranscriptionResponseMetadata;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class TranscriptionOptionsController {

    private static final Set<String> VOICEMAILS = Set.of("oliver-debit-card", "rahul-neft-transfer");

    private static final String HINT = """
            A voicemail for Floor Bank, an Indian bank.
            Branches: Koregaon Park, Viman Nagar, Andheri.
            Terms: NEFT, RTGS, IMPS, EMI, KYC.""";

    private final TranscriptionModel transcriptionModel;

    public TranscriptionOptionsController(TranscriptionModel transcriptionModel) {
        this.transcriptionModel = transcriptionModel;
    }

    @GetMapping("/voicemail/hinted")
    public Hinted hinted(@RequestParam String voicemail, @RequestParam(defaultValue = "true") boolean hint) {
        OpenAiAudioTranscriptionOptions.Builder options = OpenAiAudioTranscriptionOptions.builder()
                .language("en")
                .temperature(0f);
        if (hint) {
            options.prompt(HINT);
        }

        AudioTranscriptionResponse response =
                transcriptionModel.call(new AudioTranscriptionPrompt(load(voicemail), options.build()));
        return new Hinted(voicemail, hint, response.getResult().getOutput().strip());
    }

    @GetMapping("/voicemail/timeline")
    public Timeline timeline(@RequestParam String voicemail) {
        OpenAiAudioTranscriptionOptions options = OpenAiAudioTranscriptionOptions.builder()
                .prompt(HINT)
                .responseFormat(AudioResponseFormat.VERBOSE_JSON)
                .timestampGranularities(List.of(TranscriptionCreateParams.TimestampGranularity.SEGMENT))
                .build();

        AudioTranscriptionResponse response =
                transcriptionModel.call(new AudioTranscriptionPrompt(load(voicemail), options));
        var metadata = (OpenAiAudioTranscriptionResponseMetadata) response.getMetadata();

        List<Line> lines = metadata.getSegments().stream()
                .map(TranscriptionSegment.class::cast)
                .map(s -> new Line(seconds(s.start()), seconds(s.end()), s.text().strip()))
                .toList();
        return new Timeline(voicemail, metadata.getLanguage(), seconds(metadata.getDuration()), lines);
    }

    private static double seconds(double value) {
        return Math.round(value * 10) / 10.0;
    }

    private Resource load(String voicemail) {
        if (!VOICEMAILS.contains(voicemail)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown voicemail");
        }
        return new ClassPathResource("static/voicemails/" + voicemail + ".mp3");
    }

    public record Hinted(String voicemail, boolean hint, String text) {
    }

    public record Line(double from, double to, String text) {
    }

    public record Timeline(String voicemail, String language, double seconds, List<Line> lines) {
    }
}
