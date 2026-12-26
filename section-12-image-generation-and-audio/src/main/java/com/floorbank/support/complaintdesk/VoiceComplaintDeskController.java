package com.floorbank.support.complaintdesk;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.moderation.ModerationModel;
import org.springframework.ai.moderation.ModerationPrompt;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class VoiceComplaintDeskController {

    private static final Set<String> VOICEMAILS = Set.of("priya-bill-payment", "thomas-card-declined");
    private static final Path FOLDER = Path.of("generated-audio");
    private static final String HINT = "A voicemail for Floor Bank, an Indian bank. "
            + "Branches: Koregaon Park, Viman Nagar, Andheri. Terms: NEFT, RTGS, UPI, EMI.";

    enum Category { PAYMENT, CARD, LOAN, ACCOUNT, OTHER }

    enum Priority { LOW, NORMAL, HIGH }

    record Ticket(String customerName, Category category, Priority priority, String summary, boolean threat) {
    }

    private final TranscriptionModel transcriptionModel;
    private final ModerationModel moderationModel;
    private final ChatClient chatClient;
    private final TextToSpeechModel speechModel;

    public VoiceComplaintDeskController(TranscriptionModel transcriptionModel, ModerationModel moderationModel,
            OpenAiChatModel chatModel, TextToSpeechModel speechModel) {
        this.transcriptionModel = transcriptionModel;
        this.moderationModel = moderationModel;
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem("You file complaint tickets for Floor Bank. Use only facts from the voicemail. "
                        + "Write the summary as one short sentence. "
                        + "Set threat to true if the caller threatens staff, branches or anyone else.")
                .build();
        this.speechModel = speechModel;
    }

    @GetMapping("/complaint-desk/process")
    public DeskResult process(@RequestParam String voicemail) throws IOException {
        if (!VOICEMAILS.contains(voicemail)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown voicemail");
        }
        Map<String, Long> millis = new LinkedHashMap<>();

        long t = System.currentTimeMillis();
        var options = OpenAiAudioTranscriptionOptions.builder().language("en").prompt(HINT).temperature(0f).build();
        var audio = new ClassPathResource("static/voicemails/" + voicemail + ".mp3");
        String transcript = transcriptionModel.call(new AudioTranscriptionPrompt(audio, options))
                .getResult().getOutput().strip();
        millis.put("transcribe", System.currentTimeMillis() - t);

        t = System.currentTimeMillis();
        boolean flagged = moderationModel.call(new ModerationPrompt(transcript))
                .getResult().getOutput().getResults().get(0).isFlagged();
        millis.put("moderate", System.currentTimeMillis() - t);

        t = System.currentTimeMillis();
        Ticket ticket = chatClient.prompt()
                .user(u -> u.text("Voicemail: {text}").param("text", transcript))
                .call()
                .entity(Ticket.class);
        millis.put("classify", System.currentTimeMillis() - t);

        boolean escalate = flagged || ticket.threat();
        String route = escalate ? "safety-team" : "support-agent";
        String ticketId = "FB-" + (System.currentTimeMillis() % 100000);
        String reply = escalate
                ? "Hello %s, this is Floor Bank. We have your message, and ticket %s is open. A senior member of our team will call you today."
                        .formatted(ticket.customerName(), ticketId)
                : "Hello %s, this is Floor Bank. We have your message about your %s, and ticket %s is open. An agent will call you back today."
                        .formatted(ticket.customerName(), ticket.category().name().toLowerCase(), ticketId);

        t = System.currentTimeMillis();
        var voice = OpenAiAudioSpeechOptions.builder().voice("coral")
                .instructions("Speak warmly and calmly, like a helpful bank adviser.").build();
        byte[] mp3 = speechModel.call(new TextToSpeechPrompt(reply, voice)).getResult().getOutput();
        String replyFile = "reply-" + System.currentTimeMillis() + ".mp3";
        Files.createDirectories(FOLDER);
        Files.write(FOLDER.resolve(replyFile), mp3);
        millis.put("speak", System.currentTimeMillis() - t);

        return new DeskResult(ticketId, transcript, flagged, route, ticket, reply, replyFile, millis);
    }

    public record DeskResult(String ticketId, String transcript, boolean flagged, String route, Ticket ticket,
            String reply, String replyFile, Map<String, Long> millis) {
    }
}
