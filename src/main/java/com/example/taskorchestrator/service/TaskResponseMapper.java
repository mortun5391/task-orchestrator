package com.example.taskorchestrator.service;

import com.example.taskorchestrator.api.TaskDetails;
import com.example.taskorchestrator.api.TaskFailedResponse;
import com.example.taskorchestrator.api.TaskPendingResponse;
import com.example.taskorchestrator.api.TaskProcessingResponse;
import com.example.taskorchestrator.api.TaskSuccessResponse;
import com.example.taskorchestrator.api.TaskSummaryResponse;
import com.example.taskorchestrator.domain.TaskEntity;
import com.example.taskorchestrator.domain.TaskStatus;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

@Component
public class TaskResponseMapper {

    private final TaskService taskService;

    public TaskResponseMapper(TaskService taskService) {
        this.taskService = taskService;
    }

    public TaskDetails toDetails(TaskEntity entity) {
        TaskStatus status = entity.getStatus();
        if (status == TaskStatus.PENDING) {
            return new TaskPendingResponse(
                    entity.getId(),
                    status,
                    entity.getType(),
                    entity.getPriority(),
                    entity.getCreatedAt(),
                    entity.getNextRunAt()
            );
        }
        if (status == TaskStatus.PROCESSING) {
            return new TaskProcessingResponse(
                    entity.getId(),
                    status,
                    entity.getType(),
                    entity.getPriority(),
                    entity.getCreatedAt(),
                    entity.getStartedAt()
            );
        }
        if (status == TaskStatus.SUCCESS) {
            JsonNode result = taskService.toJsonNode(entity.getResultJson());
            return new TaskSuccessResponse(
                    entity.getId(),
                    status,
                    entity.getType(),
                    entity.getPriority(),
                    entity.getCreatedAt(),
                    entity.getStartedAt(),
                    entity.getFinishedAt(),
                    result
            );
        }
        return new TaskFailedResponse(
                entity.getId(),
                status,
                entity.getType(),
                entity.getPriority(),
                entity.getCreatedAt(),
                entity.getStartedAt(),
                entity.getFinishedAt(),
                entity.getErrorMessage()
        );
    }

    public TaskSummaryResponse toSummary(TaskEntity entity) {
        return new TaskSummaryResponse(
                entity.getId(),
                entity.getStatus(),
                entity.getType(),
                entity.getPriority(),
                entity.getCreatedAt()
        );
    }
}
