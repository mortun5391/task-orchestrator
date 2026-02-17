package com.example.taskorchestrator.api;

import com.example.taskorchestrator.domain.TaskPriority;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateTaskRequest(
        @NotBlank String type,
        @NotNull TaskPriority priority,
        @NotNull JsonNode payload,
        Integer maxRetries
) {
}
