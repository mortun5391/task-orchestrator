package com.example.taskorchestrator.api;

import com.example.taskorchestrator.domain.TaskEntity;
import com.example.taskorchestrator.domain.TaskPriority;
import com.example.taskorchestrator.domain.TaskStatus;
import com.example.taskorchestrator.service.TaskResponseMapper;
import com.example.taskorchestrator.service.TaskService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;
    private final TaskResponseMapper responseMapper;

    public TaskController(TaskService taskService, TaskResponseMapper responseMapper) {
        this.taskService = taskService;
        this.responseMapper = responseMapper;
    }

    @PostMapping
    public ResponseEntity<TaskCreatedResponse> createTask(@Valid @org.springframework.web.bind.annotation.RequestBody CreateTaskRequest request) {
        TaskEntity task = taskService.createTask(request.type(), request.priority(), request.payload(), request.maxRetries());
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(task.getId())
                .toUri();
        TaskCreatedResponse response = new TaskCreatedResponse(task.getId(), task.getStatus(), task.getCreatedAt());
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public TaskDetails getTask(@PathVariable("id") UUID id) {
        TaskEntity task = taskService.getTask(id);
        return responseMapper.toDetails(task);
    }

    @GetMapping
    public Page<TaskSummaryResponse> listTasks(@RequestParam(value = "status", required = false) TaskStatus status,
                                               @RequestParam(value = "type", required = false) String type,
                                               @RequestParam(value = "priority", required = false) TaskPriority priority,
                                               Pageable pageable) {
        Page<TaskEntity> page = taskService.listTasks(status, type, priority, pageable);
        return page.map(responseMapper::toSummary);
    }
}
