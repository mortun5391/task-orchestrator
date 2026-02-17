package com.example.taskorchestrator.api;

import com.example.taskorchestrator.domain.TaskPriority;
import com.example.taskorchestrator.domain.TaskStatus;
import java.time.Instant;
import java.util.UUID;

public record TaskSummaryResponse(
        UUID id,
        TaskStatus status,
        String type,
        TaskPriority priority,
        Instant createdAt
) {
}
