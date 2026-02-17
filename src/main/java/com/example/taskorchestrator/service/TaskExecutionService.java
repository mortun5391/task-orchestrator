package com.example.taskorchestrator.service;

import com.example.taskorchestrator.config.TaskOrchestratorProperties;
import com.example.taskorchestrator.domain.TaskEntity;
import com.example.taskorchestrator.domain.TaskRepository;
import com.example.taskorchestrator.domain.TaskStatus;
import com.example.taskorchestrator.handlers.TaskHandler;
import com.example.taskorchestrator.handlers.TaskHandlerRegistry;
import com.example.taskorchestrator.handlers.TaskResult;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskExecutionService {

    private final TaskRepository taskRepository;
    private final TaskHandlerRegistry handlerRegistry;
    private final TaskService taskService;
    private final TaskOrchestratorProperties properties;

    public TaskExecutionService(TaskRepository taskRepository,
                                TaskHandlerRegistry handlerRegistry,
                                TaskService taskService,
                                TaskOrchestratorProperties properties) {
        this.taskRepository = taskRepository;
        this.handlerRegistry = handlerRegistry;
        this.taskService = taskService;
        this.properties = properties;
    }

    @Transactional
    public void executeTask(UUID taskId, String workerId) {
        Optional<TaskEntity> maybeTask = taskRepository.findById(taskId);
        if (maybeTask.isEmpty()) {
            return;
        }

        TaskEntity task = maybeTask.get();
        if (task.getStatus() != TaskStatus.PROCESSING || !workerId.equals(task.getWorkerId())) {
            return;
        }

        Optional<TaskHandler> handlerOpt = handlerRegistry.findHandler(task.getType());
        if (handlerOpt.isEmpty()) {
            markFailed(task, "No handler registered for type: " + task.getType());
            return;
        }

        JsonNode payload = taskService.toJsonNode(task.getPayloadJson());
        if (payload == null) {
            payload = com.fasterxml.jackson.databind.node.JsonNodeFactory.instance.objectNode();
        }
        TaskResult result;
        try {
            result = handlerOpt.get().execute(payload);
        } catch (Exception ex) {
            result = new TaskResult.RetryableFailure(ex.getMessage() != null ? ex.getMessage() : "handler error");
        }

        if (result instanceof TaskResult.Success success) {
            markSuccess(task, success.result());
        } else if (result instanceof TaskResult.RetryableFailure retryableFailure) {
            markRetry(task, retryableFailure.message());
        } else if (result instanceof TaskResult.FatalFailure fatalFailure) {
            markFailed(task, fatalFailure.message());
        } else {
            markFailed(task, "unknown task result");
        }
    }

    private void markSuccess(TaskEntity task, JsonNode result) {
        task.setStatus(TaskStatus.SUCCESS);
        task.setResultJson(taskService.toJson(result));
        task.setErrorMessage(null);
        task.setFinishedAt(Instant.now());
        task.setUpdatedAt(Instant.now());
        task.setNextRunAt(null);
        task.setWorkerId(null);
        taskRepository.save(task);
    }

    private void markRetry(TaskEntity task, String message) {
        int nextRetryCount = task.getRetryCount() + 1;
        if (nextRetryCount > task.getMaxRetries()) {
            markFailed(task, message);
            return;
        }
        task.setRetryCount(nextRetryCount);
        task.setStatus(TaskStatus.PENDING);
        task.setErrorMessage(message);
        task.setResultJson(null);
        task.setWorkerId(null);
        task.setStartedAt(null);
        task.setFinishedAt(null);
        task.setNextRunAt(Instant.now().plusMillis(properties.retry().backoffMs()));
        task.setUpdatedAt(Instant.now());
        taskRepository.save(task);
    }

    private void markFailed(TaskEntity task, String message) {
        task.setStatus(TaskStatus.FAILED);
        task.setErrorMessage(message);
        task.setResultJson(null);
        task.setFinishedAt(Instant.now());
        task.setUpdatedAt(Instant.now());
        task.setNextRunAt(null);
        task.setWorkerId(null);
        taskRepository.save(task);
    }
}
