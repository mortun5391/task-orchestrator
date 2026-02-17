package com.example.taskorchestrator.handlers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Component;

@Component
public class ImageResizeTaskHandler implements TaskHandler {

    private final ObjectMapper objectMapper;

    public ImageResizeTaskHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String type() {
        return "IMAGE_RESIZE";
    }

    @Override
    public TaskResult execute(JsonNode payload) {
        String source = payload.path("source").asText("unknown");
        int width = payload.path("width").asInt(0);
        int height = payload.path("height").asInt(0);
        if (width <= 0 || height <= 0) {
            return new TaskResult.FatalFailure("width and height must be positive");
        }
        ObjectNode result = objectMapper.createObjectNode();
        result.put("source", source);
        result.put("width", width);
        result.put("height", height);
        result.put("status", "resized");
        return new TaskResult.Success(result);
    }
}
