package com.floorbank.support.images;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import org.springframework.ai.image.Image;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ImageBasicsController {

    private static final Path FOLDER = Path.of("generated-images");

    private final ImageModel imageModel;

    public ImageBasicsController(ImageModel imageModel) {
        this.imageModel = imageModel;
    }

    @GetMapping("/images/generate")
    public GeneratedImage generate(@RequestParam String prompt) throws IOException {
        long start = System.currentTimeMillis();
        ImageResponse response = imageModel.call(new ImagePrompt(prompt));
        Image image = response.getResult().getOutput();

        byte[] png = Base64.getDecoder().decode(image.getB64Json());
        Files.createDirectories(FOLDER);
        String name = "image-" + System.currentTimeMillis() + ".png";
        Files.write(FOLDER.resolve(name), png);

        return new GeneratedImage(name, png.length / 1024, System.currentTimeMillis() - start);
    }

    @GetMapping(value = "/images/file/{name}", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] file(@PathVariable String name) throws IOException {
        if (!name.matches("image-\\d+\\.png")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown file");
        }
        return Files.readAllBytes(FOLDER.resolve(name));
    }

    public record GeneratedImage(String file, long kilobytes, long millis) {
    }
}
