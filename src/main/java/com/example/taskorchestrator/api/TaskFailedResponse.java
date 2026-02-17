package com.example.taskorchestrator.api;

import com.example.taskorchestrator.domain.TaskPriority;
import com.example.taskorchestrator.domain.TaskStatus;
import com.fasterxml.jackson.annotation.JsonTypeName;
import java.time.Instant;
import java.util.UUID;

@JsonTypeName("FAILED")
public record TaskFailedResponse(
        UUID id,
        TaskStatus status,
        String type,
        TaskPriority priority,
        Instant createdAt,
        Instant startedAt,
        Instant finishedAt,
        String errorMessage
) implements TaskDetails {
}
