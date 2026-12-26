package com.floorbank.support.images;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Map;
import java.util.Set;

import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class BannerController {

    private static final Path FOLDER = Path.of("generated-images");
    private static final Map<String, Size> FORMATS = Map.of(
            "wide", new Size(1536, 1024),
            "square", new Size(1024, 1024),
            "tall", new Size(1024, 1536));
    private static final Set<String> QUALITIES = Set.of("low", "medium", "high");

    private final ImageModel imageModel;

    public BannerController(ImageModel imageModel) {
        this.imageModel = imageModel;
    }

    @GetMapping("/images/banner")
    public Banner banner(@RequestParam String scene,
                         @RequestParam(defaultValue = "wide") String format,
                         @RequestParam(defaultValue = "medium") String quality) throws IOException {
        Size size = FORMATS.get(format);
        if (size == null || !QUALITIES.contains(quality)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown format or quality");
        }

        String prompt = """
                A marketing banner for an Indian bank: %s.
                Warm, bright colours and a photographic style.
                Leave plain space on the left for a headline. No words or letters in the image.""".formatted(scene);

        OpenAiImageOptions options = OpenAiImageOptions.builder()
                .width(size.width())
                .height(size.height())
                .quality(quality)
                .n(1)
                .build();

        long start = System.currentTimeMillis();
        ImageResponse response = imageModel.call(new ImagePrompt(prompt, options));
        byte[] png = Base64.getDecoder().decode(response.getResult().getOutput().getB64Json());

        Files.createDirectories(FOLDER);
        String name = "image-" + System.currentTimeMillis() + ".png";
        Files.write(FOLDER.resolve(name), png);

        return new Banner(name, size.width() + "x" + size.height(), quality,
                png.length / 1024, System.currentTimeMillis() - start);
    }

    record Size(int width, int height) {
    }

    public record Banner(String file, String size, String quality, long kilobytes, long millis) {
    }
}
