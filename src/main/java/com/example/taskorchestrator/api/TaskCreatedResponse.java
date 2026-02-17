package com.example.taskorchestrator.api;

import com.example.taskorchestrator.domain.TaskStatus;
import java.time.Instant;
import java.util.UUID;

public record TaskCreatedResponse(
        UUID id,
        TaskStatus status,
        Instant createdAt
) {
}
