package com.example.taskorchestrator.handlers;

import com.fasterxml.jackson.databind.JsonNode;

public sealed interface TaskResult permits TaskResult.Success, TaskResult.RetryableFailure, TaskResult.FatalFailure {

    record Success(JsonNode result) implements TaskResult { }

    record RetryableFailure(String message) implements TaskResult { }

    record FatalFailure(String message) implements TaskResult { }
}
