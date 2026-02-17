package com.example.taskorchestrator.handlers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Component;

@Component
public class ReportGenerationTaskHandler implements TaskHandler {

    private final ObjectMapper objectMapper;

    public ReportGenerationTaskHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String type() {
        return "REPORT_GENERATION";
    }

    @Override
    public TaskResult execute(JsonNode payload) {
        String reportName = payload.path("name").asText("report");
        if (reportName.length() < 3) {
            return new TaskResult.RetryableFailure("report name is too short, retry later");
        }
        ObjectNode result = objectMapper.createObjectNode();
        result.put("name", reportName);
        result.put("status", "generated");
        result.put("pages", payload.path("pages").asInt(1));
        return new TaskResult.Success(result);
    }
}
