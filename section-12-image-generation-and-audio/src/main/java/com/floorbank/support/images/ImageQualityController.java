package com.floorbank.support.images;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ImageQualityController {

    private static final Path FOLDER = Path.of("generated-images");
    private static final List<String> QUALITIES = List.of("low", "medium", "high");

    private final ImageModel imageModel;

    public ImageQualityController(ImageModel imageModel) {
        this.imageModel = imageModel;
    }

    @GetMapping("/images/compare")
    public List<QualityResult> compare(@RequestParam String scene) throws IOException {
        Files.createDirectories(FOLDER);
        List<QualityResult> results = new ArrayList<>();

        for (String quality : QUALITIES) {
            OpenAiImageOptions options = OpenAiImageOptions.builder()
                    .width(1024)
                    .height(1024)
                    .quality(quality)
                    .build();

            long start = System.currentTimeMillis();
            ImageResponse response = imageModel.call(new ImagePrompt(scene, options));
            long millis = System.currentTimeMillis() - start;

            byte[] png = Base64.getDecoder().decode(response.getResult().getOutput().getB64Json());
            byte[] jpg = toJpeg(png, 0.85f);
            String name = "image-" + System.currentTimeMillis();
            Files.write(FOLDER.resolve(name + ".png"), png);
            Files.write(FOLDER.resolve(name + ".jpg"), jpg);

            results.add(new QualityResult(quality, name + ".png", millis, png.length / 1024, jpg.length / 1024));
        }
        return results;
    }

    private byte[] toJpeg(byte[] png, float quality) throws IOException {
        BufferedImage source = ImageIO.read(new ByteArrayInputStream(png));
        BufferedImage rgb = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = rgb.createGraphics();
        graphics.drawImage(source, 0, 0, Color.WHITE, null);
        graphics.dispose();

        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();
        ImageWriteParam params = writer.getDefaultWriteParam();
        params.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        params.setCompressionQuality(quality);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ImageOutputStream stream = ImageIO.createImageOutputStream(out)) {
            writer.setOutput(stream);
            writer.write(null, new IIOImage(rgb, null, null), params);
        } finally {
            writer.dispose();
        }
        return out.toByteArray();
    }

    public record QualityResult(String quality, String file, long millis, long pngKilobytes, long jpgKilobytes) {
    }
}
