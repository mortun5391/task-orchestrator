package com.example.taskorchestrator.api;

import com.example.taskorchestrator.domain.TaskPriority;
import com.example.taskorchestrator.domain.TaskStatus;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.time.Instant;
import java.util.UUID;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "status", visible = true)
@JsonSubTypes({
        @JsonSubTypes.Type(value = TaskPendingResponse.class, name = "PENDING"),
        @JsonSubTypes.Type(value = TaskProcessingResponse.class, name = "PROCESSING"),
        @JsonSubTypes.Type(value = TaskSuccessResponse.class, name = "SUCCESS"),
        @JsonSubTypes.Type(value = TaskFailedResponse.class, name = "FAILED")
})
public sealed interface TaskDetails permits TaskPendingResponse, TaskProcessingResponse, TaskSuccessResponse, TaskFailedResponse {
    UUID id();

    TaskStatus status();

    String type();

    TaskPriority priority();

    Instant createdAt();
}
