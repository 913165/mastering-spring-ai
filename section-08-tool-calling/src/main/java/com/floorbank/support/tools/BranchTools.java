package com.floorbank.support.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.Map;

public class BranchTools {

    private static final Logger log = LoggerFactory.getLogger(BranchTools.class);

    public record BranchHours(String city, String weekdays, String saturday, String sunday) {
    }

    private final Map<String, BranchHours> hours = Map.of(
            "pune", new BranchHours("Pune", "9:30 to 16:30", "9:30 to 13:30, closed on 2nd and 4th Saturday", "Closed"),
            "mumbai", new BranchHours("Mumbai", "9:30 to 17:00", "9:30 to 14:00", "Closed"));

    @Tool(description = "Get the opening hours of the Floor Bank branch in a city")
    public BranchHours branchHours(@ToolParam(description = "The city, for example Pune") String city) {
        log.info("Tool called: branchHours({})", city);
        return hours.get(city.toLowerCase());
    }
}
