package com.floorbank.support.casestudy;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.converter.MapOutputConverter;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/case-study/statement")
public class StatementController {

    private final ChatClient chatClient;
    private final Resource systemFile;
    private final Resource labelsFile;
    private final Resource summaryFile;

    public StatementController(ChatClient.Builder builder,
                               @Value("classpath:/prompts/statement-system.st") Resource systemFile,
                               @Value("classpath:/prompts/statement-labels.st") Resource labelsFile,
                               @Value("classpath:/prompts/statement-summary.st") Resource summaryFile) {
        this.chatClient = builder.build();
        this.systemFile = systemFile;
        this.labelsFile = labelsFile;
        this.summaryFile = summaryFile;
    }

    @GetMapping("/explain")
    public Map<String, Object> explain(@RequestParam String lines,
                                       @RequestParam(defaultValue = "false") boolean detailed) {
        List<String> entries = lines.lines().map(String::strip).filter(l -> !l.isEmpty()).toList();
        Message system = new SystemPromptTemplate(systemFile).createMessage();

        PromptTemplate labelsTemplate = PromptTemplate.builder()
                .renderer(StTemplateRenderer.builder()
                        .startDelimiterToken('<')
                        .endDelimiterToken('>')
                        .build())
                .resource(labelsFile)
                .build();

        String reply = chatClient.prompt()
                .messages(system,
                        new UserMessage("UPI-ZOMATO-ORDER 8812\nATM WDL MG ROAD"),
                        new AssistantMessage("{\"labels\": [\"food\", \"cash\"]}"),
                        labelsTemplate.createMessage(Map.of("lines", String.join("\n", entries))))
                .call()
                .content();
        List<?> labels = (List<?>) new MapOutputConverter().convert(reply).get("labels");

        List<StatementLine> rows = IntStream.range(0, entries.size())
                .mapToObj(i -> new StatementLine(entries.get(i), i < labels.size() ? labels.get(i).toString() : "other"))
                .toList();

        String labelled = rows.stream().map(r -> r.line() + " = " + r.label()).collect(Collectors.joining("\n"));
        Prompt summary = new Prompt(List.of(system, new PromptTemplate(summaryFile)
                .createMessage(Map.of("labelled", labelled, "sentences", detailed ? 3 : 2))));
        if (detailed) {
            summary = summary.augmentSystemMessage(system.getText() + " End with one practical tip to save money.");
        }
        String text = chatClient.prompt(summary).call().content();

        return Map.of("rows", rows, "summary", text);
    }
}
