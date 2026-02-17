package com.example.taskorchestrator.api;

import java.time.Instant;

public record ApiError(
        String message,
        Instant timestamp
) {
}
