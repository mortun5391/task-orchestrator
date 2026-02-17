package com.example.taskorchestrator.api;

import com.example.taskorchestrator.domain.TaskPriority;
import com.example.taskorchestrator.domain.TaskStatus;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;
import java.util.UUID;

@JsonTypeName("SUCCESS")
public record TaskSuccessResponse(
        UUID id,
        TaskStatus status,
        String type,
        TaskPriority priority,
        Instant createdAt,
        Instant startedAt,
        Instant finishedAt,
        JsonNode result
) implements TaskDetails {
}
