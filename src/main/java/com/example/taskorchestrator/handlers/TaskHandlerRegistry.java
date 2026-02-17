package com.example.taskorchestrator.handlers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class TaskHandlerRegistry {

    private final Map<String, TaskHandler> handlers;

    public TaskHandlerRegistry(List<TaskHandler> handlers) {
        Map<String, TaskHandler> map = new HashMap<>();
        for (TaskHandler handler : handlers) {
            map.put(handler.type(), handler);
        }
        this.handlers = Map.copyOf(map);
    }

    public Optional<TaskHandler> findHandler(String type) {
        return Optional.ofNullable(handlers.get(type));
    }

    public Map<String, TaskHandler> handlers() {
        return handlers;
    }
}
