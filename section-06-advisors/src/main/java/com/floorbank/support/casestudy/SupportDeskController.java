package com.floorbank.support.casestudy;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.floorbank.support.advisor.AccountMaskingAdvisor;
import com.floorbank.support.advisor.ChannelAdvisor;
import com.floorbank.support.advisor.KnownAnswerAdvisor;
import com.floorbank.support.advisor.WordLimitAdvisor;

@RestController
@RequestMapping("/case-study/desk")
public class SupportDeskController {

    private final ChatClient chatClient;

    public SupportDeskController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India.")
                .defaultAdvisors(
                        new AccountMaskingAdvisor() {
                            @Override public int getOrder() { return 100; }
                            @Override public String getName() { return "AccountMaskingAdvisor"; }
                        },
                        new KnownAnswerAdvisor() { @Override public int getOrder() { return 200; } },
                        new ChannelAdvisor() {
                            @Override public int getOrder() { return 300; }
                            @Override public String getName() { return "ChannelAdvisor"; }
                        },
                        new WordLimitAdvisor(60, 2) { @Override public int getOrder() { return 400; } },
                        new ModelCallRecorder())
                .build();
    }

    @GetMapping
    public Map<String, Object> ask(@RequestParam String question, @RequestParam String channel) {
        List<String> trace = new ArrayList<>();
        String answer = chatClient.prompt()
                .user(question)
                .advisors(a -> a.param(ChannelAdvisor.CHANNEL, channel)
                        .param(ModelCallRecorder.TRACE, trace))
                .call()
                .content();
        long modelCalls = trace.stream().filter(step -> step.startsWith("Model call")).count();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("answer", answer);
        out.put("modelCalls", modelCalls);
        out.put("trace", trace);
        return out;
    }
}
