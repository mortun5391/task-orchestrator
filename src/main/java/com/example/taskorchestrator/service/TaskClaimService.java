package com.example.taskorchestrator.service;

import com.example.taskorchestrator.domain.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskClaimService {

    private final TaskRepository taskRepository;

    public TaskClaimService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional
    public int claimNextBatch(String workerId, int limit) {
        return taskRepository.claimNextBatch(workerId, limit);
    }
}
