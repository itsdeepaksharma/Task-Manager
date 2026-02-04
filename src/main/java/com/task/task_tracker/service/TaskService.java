package com.task.task_tracker.service;



import com.task.task_tracker.entity.task;
import com.task.task_tracker.entity.TaskStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskService {
    
    // CRUD operations
    task createTask(task task);

    Optional<task> getTaskById(Long id);

    List<task> getAllTasks();

    task updateTask(Long id, task taskDetails);

    void deleteTask(Long id);
    
    // Additional business methods
    List<task> getTasksByStatus(TaskStatus status);

    List<task> getTasksByTitleContaining(String title);

    List<task> getTasksDueBefore(LocalDate date);

    task updateTaskStatus(Long id, TaskStatus status);

}
