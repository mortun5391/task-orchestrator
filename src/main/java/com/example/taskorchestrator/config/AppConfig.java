package com.example.taskorchestrator.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(TaskOrchestratorProperties.class)
public class AppConfig {

    @Bean(destroyMethod = "close")
    public ExecutorService taskExecutorService() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
}
