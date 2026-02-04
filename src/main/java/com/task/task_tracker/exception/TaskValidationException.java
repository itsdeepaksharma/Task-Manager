package com.task.task_tracker.exception;

public class TaskValidationException extends RuntimeException {
    
    public TaskValidationException(String message) {
        super(message);
    }
}
