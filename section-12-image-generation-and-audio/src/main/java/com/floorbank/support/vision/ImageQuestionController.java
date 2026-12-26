package com.floorbank.support.vision;

import java.util.Set;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.messages.part.MediaPart;
import org.springframework.ai.chat.messages.part.TextPart;
import org.springframework.ai.content.Media;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ImageQuestionController {

    private static final Set<String> PHOTOS = Set.of("damaged-card-front", "damaged-card-back", "atm-error");

    private final ChatClient chatClient;

    public ImageQuestionController(OpenAiChatModel chatModel) {
        this.chatClient = ChatClient.builder(chatModel)
                .defaultSystem("""
                        You are the Floor Bank help desk. Answer in plain text, in three short sentences at most.
                        Never repeat a card number, even a partial one.""")
                .build();
    }

    @GetMapping("/vision/ask")
    public VisionAnswer ask(@RequestParam String photo, @RequestParam String question) {
        String answer = chatClient.prompt()
                .user(u -> u.text(question)
                        .media(MimeTypeUtils.IMAGE_JPEG, load(photo)))
                .call()
                .content();
        return new VisionAnswer(photo, answer);
    }

    @GetMapping("/vision/ask/both-sides")
    public VisionAnswer bothSides(@RequestParam String question) {
        UserMessage message = UserMessage.builder()
                .part(TextPart.of(question))
                .part(TextPart.of("Front of the card:"))
                .part(MediaPart.of(new Media(MimeTypeUtils.IMAGE_JPEG, load("damaged-card-front"))))
                .part(TextPart.of("Back of the card:"))
                .part(MediaPart.of(new Media(MimeTypeUtils.IMAGE_JPEG, load("damaged-card-back"))))
                .build();

        String answer = chatClient.prompt()
                .messages(message)
                .call()
                .content();
        return new VisionAnswer("damaged-card-front, damaged-card-back", answer);
    }

    private Resource load(String photo) {
        if (!PHOTOS.contains(photo)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown photo");
        }
        return new ClassPathResource("static/photos/" + photo + ".jpg");
    }

    public record VisionAnswer(String photo, String answer) {
    }
}
