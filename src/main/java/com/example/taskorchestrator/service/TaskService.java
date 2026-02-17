package com.example.taskorchestrator.service;

import com.example.taskorchestrator.config.TaskOrchestratorProperties;
import com.example.taskorchestrator.domain.TaskEntity;
import com.example.taskorchestrator.domain.TaskPriority;
import com.example.taskorchestrator.domain.TaskRepository;
import com.example.taskorchestrator.domain.TaskStatus;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ObjectMapper objectMapper;
    private final TaskOrchestratorProperties properties;

    public TaskService(TaskRepository taskRepository,
                       ObjectMapper objectMapper,
                       TaskOrchestratorProperties properties) {
        this.taskRepository = taskRepository;
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    @Transactional
    public TaskEntity createTask(String type, TaskPriority priority, JsonNode payload, Integer maxRetriesOverride) {
        TaskEntity entity = new TaskEntity();
        entity.setId(UUID.randomUUID());
        entity.setType(normalizeType(type));
        entity.setPriority(priority);
        entity.setStatus(TaskStatus.PENDING);
        entity.setPayloadJson(toJson(payload));
        entity.setResultJson(null);
        entity.setErrorMessage(null);
        entity.setRetryCount(0);
        int maxRetries = maxRetriesOverride != null ? maxRetriesOverride : properties.retry().maxRetries();
        entity.setMaxRetries(Math.max(0, maxRetries));
        entity.setNextRunAt(null);
        Instant now = Instant.now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        entity.setStartedAt(null);
        entity.setFinishedAt(null);
        entity.setWorkerId(null);
        return taskRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public TaskEntity getTask(UUID id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Page<TaskEntity> listTasks(TaskStatus status, String type, TaskPriority priority, Pageable pageable) {
        return taskRepository.findFiltered(status, normalizeType(type), priority, pageable);
    }

    public JsonNode toJsonNode(String json) {
        try {
            if (json == null) {
                return null;
            }
            return objectMapper.readTree(json);
        } catch (Exception ex) {
            return null;
        }
    }

    public String toJson(JsonNode node) {
        try {
            if (node == null) {
                return null;
            }
            return objectMapper.writeValueAsString(node);
        } catch (Exception ex) {
            return null;
        }
    }

    private String normalizeType(String type) {
        if (type == null) {
            return null;
        }
        String normalized = type.trim();
        if (normalized.isEmpty()) {
            return null;
        }
        return normalized.toUpperCase(Locale.ROOT);
    }
}
