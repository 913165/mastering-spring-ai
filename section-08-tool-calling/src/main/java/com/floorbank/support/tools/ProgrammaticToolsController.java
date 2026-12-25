package com.floorbank.support.tools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.ai.tool.method.MethodToolCallback;
import org.springframework.ai.tool.support.ToolDefinitions;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Method;

@RestController
public class ProgrammaticToolsController {

    private final ChatClient chatClient;

    public ProgrammaticToolsController(ChatClient.Builder builder) {
        ToolCallback rateTool = FunctionToolCallback
                .builder("fixedDepositRate", new FixedDepositRates())
                .description("Get the Floor Bank fixed deposit interest rate, in percent per year, for a term in months")
                .inputType(FixedDepositRates.Quote.class)
                .build();

        Method emiMethod = ReflectionUtils.findMethod(LoanCalculator.class, "monthlyEmi",
                double.class, double.class, int.class);
        ToolCallback emiTool = MethodToolCallback.builder()
                .toolDefinition(ToolDefinitions.builder(emiMethod)
                        .description("Calculate the monthly EMI, in rupees, for a loan amount, a yearly interest rate and a term in months")
                        .build())
                .toolMethod(emiMethod)
                .toolObject(new LoanCalculator())
                .build();

        this.chatClient = builder
                .defaultSystem("You are the support assistant of Floor Bank, a bank in India. Keep answers short.")
                .defaultToolCallbacks(rateTool, emiTool)
                .build();
    }

    @GetMapping("/tools/programmatic")
    public String ask(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }
}
