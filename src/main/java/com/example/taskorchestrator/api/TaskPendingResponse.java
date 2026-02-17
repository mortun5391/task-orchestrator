package com.example.taskorchestrator.api;

import com.example.taskorchestrator.domain.TaskPriority;
import com.example.taskorchestrator.domain.TaskStatus;
import com.fasterxml.jackson.annotation.JsonTypeName;
import java.time.Instant;
import java.util.UUID;

@JsonTypeName("PENDING")
public record TaskPendingResponse(
        UUID id,
        TaskStatus status,
        String type,
        TaskPriority priority,
        Instant createdAt,
        Instant nextRunAt
) implements TaskDetails {
}
