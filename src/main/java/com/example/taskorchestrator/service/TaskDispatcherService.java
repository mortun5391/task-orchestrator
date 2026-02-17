package com.example.taskorchestrator.service;

import com.example.taskorchestrator.config.TaskOrchestratorProperties;
import com.example.taskorchestrator.domain.TaskEntity;
import com.example.taskorchestrator.domain.TaskRepository;
import com.example.taskorchestrator.domain.TaskStatus;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class TaskDispatcherService {

    private final TaskRepository taskRepository;
    private final TaskExecutionService executionService;
    private final TaskClaimService claimService;
    private final ExecutorService executorService;
    private final TaskOrchestratorProperties properties;
    private final String workerId;

    public TaskDispatcherService(TaskRepository taskRepository,
                                 TaskExecutionService executionService,
                                 TaskClaimService claimService,
                                 ExecutorService executorService,
                                 TaskOrchestratorProperties properties) {
        this.taskRepository = taskRepository;
        this.executionService = executionService;
        this.claimService = claimService;
        this.executorService = executorService;
        this.properties = properties;
        this.workerId = "worker-" + UUID.randomUUID();
    }

    @Scheduled(fixedDelayString = "${taskorchestrator.dispatcher.interval-ms:1000}")
    public void dispatch() {
        String leaseId = workerId + ":" + UUID.randomUUID();
        int claimed = claimService.claimNextBatch(leaseId, properties.dispatcher().batchSize());
        if (claimed == 0) {
            return;
        }
        List<TaskEntity> tasks = taskRepository.findByWorkerIdAndStatus(leaseId, TaskStatus.PROCESSING);
        for (TaskEntity task : tasks) {
            executorService.submit(() -> executionService.executeTask(task.getId(), leaseId));
        }
    }
}
