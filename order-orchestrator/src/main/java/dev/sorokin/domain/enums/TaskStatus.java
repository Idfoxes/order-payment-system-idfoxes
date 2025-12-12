package dev.sorokin.domain.enums;

public enum TaskStatus {
    NEW,
    IN_PROGRESS,
    SUCCEEDED,
    FAILED_RETRYABLE,
    FAILED_NON_RETRYABLE
}
