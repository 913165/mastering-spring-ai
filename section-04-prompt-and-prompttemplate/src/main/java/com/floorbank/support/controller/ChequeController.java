package com.floorbank.support.controller;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChequeController {

    private final ChatClient chatClient;
    private final Resource systemResource;
    private final Resource userResource;

    public ChequeController(ChatClient.Builder builder,
                            @Value("classpath:/prompts/cheque-system.st") Resource systemResource,
                            @Value("classpath:/prompts/cheque-user.st") Resource userResource) {
        this.chatClient = builder.build();
        this.systemResource = systemResource;
        this.userResource = userResource;
    }

    @GetMapping("/template/cheque")
    public Map<String, Object> cheque(@RequestParam int amount,
                                      @RequestParam String payee,
                                      @RequestParam String reason) {
        Message systemMessage = new SystemPromptTemplate(systemResource)
                .createMessage(Map.of("sentences", 3));
        Message userMessage = new PromptTemplate(userResource)
                .createMessage(Map.of("amount", amount, "payee", payee, "reason", reason));

        String answer = chatClient.prompt(new Prompt(List.of(systemMessage, userMessage))).call().content();

        return Map.of("template", userResource.getFilename(), "answer", answer);
    }
}
