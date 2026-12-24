package com.floorbank.support.controller;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DocumentsController {

    private final ChatClient chatClient;

    public DocumentsController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/template/documents")
    public Map<String, Object> documents(@RequestParam String task,
                                         @RequestParam(defaultValue = "5") int count) {
        ListOutputConverter converter = new ListOutputConverter(new DefaultConversionService());

        PromptTemplate template = new PromptTemplate(
                "List {count} documents a customer needs to {task} at Floor Bank, a bank in India. "
                + "Give only the document names. {format}");
        Prompt prompt = template.create(Map.of("count", count, "task", task, "format", converter.getFormat()));

        String text = chatClient.prompt(prompt).call().content();
        List<String> documents = converter.convert(text);

        return Map.of("count", documents.size(), "documents", documents);
    }
}
