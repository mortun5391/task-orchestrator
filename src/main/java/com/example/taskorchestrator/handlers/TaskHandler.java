package com.example.taskorchestrator.handlers;

import com.fasterxml.jackson.databind.JsonNode;

public interface TaskHandler {
    String type();

    TaskResult execute(JsonNode payload) throws Exception;
}
