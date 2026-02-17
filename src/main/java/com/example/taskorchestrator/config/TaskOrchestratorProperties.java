package com.example.taskorchestrator.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "taskorchestrator")
public record TaskOrchestratorProperties(
        Dispatcher dispatcher,
        Retry retry
) {
    public TaskOrchestratorProperties {
        if (dispatcher == null) {
            dispatcher = new Dispatcher(10, 1000);
        } else {
            int batchSize = dispatcher.batchSize() <= 0 ? 1 : dispatcher.batchSize();
            long intervalMs = dispatcher.intervalMs() <= 0 ? 1000 : dispatcher.intervalMs();
            dispatcher = new Dispatcher(batchSize, intervalMs);
        }
        if (retry == null) {
            retry = new Retry(3, 2000);
        } else {
            int maxRetries = Math.max(0, retry.maxRetries());
            long backoffMs = Math.max(0, retry.backoffMs());
            retry = new Retry(maxRetries, backoffMs);
        }
    }

    public record Dispatcher(int batchSize, long intervalMs) { }

    public record Retry(int maxRetries, long backoffMs) { }
}
