package com.example.taskorchestrator.api;

import com.example.taskorchestrator.domain.TaskPriority;
import com.example.taskorchestrator.domain.TaskStatus;
import com.fasterxml.jackson.annotation.JsonTypeName;
import java.time.Instant;
import java.util.UUID;

@JsonTypeName("PROCESSING")
public record TaskProcessingResponse(
        UUID id,
        TaskStatus status,
        String type,
        TaskPriority priority,
        Instant createdAt,
        Instant startedAt
) implements TaskDetails {
}
