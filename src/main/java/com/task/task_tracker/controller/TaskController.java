package com.task.task_tracker.controller;

import com.task.task_tracker.dto.TaskDto;
import com.task.task_tracker.entity.TaskStatus;
import com.task.task_tracker.entity.task;
import com.task.task_tracker.mapper.TaskMapper;
import com.task.task_tracker.service.TaskService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private static final Logger logger = LoggerFactory.getLogger(TaskController.class);

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskMapper taskMapper;

    @PostMapping("/create-task")
    public ResponseEntity<TaskDto> createTask(@Valid @RequestBody TaskDto taskDto) {
        logger.info("Received request to create task: {}", taskDto.getTitle());
        
        try {
            task task = taskMapper.toEntity(taskDto);
            task createdTask = taskService.createTask(task);
            TaskDto responseDto = taskMapper.toDto(createdTask);
            
            logger.info("Successfully created task with ID: {}", responseDto.getId());
            return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
        } catch (Exception e) {
            logger.error("Failed to create task: {}", taskDto.getTitle(), e);
            throw e;
        }
    }

    @GetMapping("/get-all-tasks")
    public ResponseEntity<List<TaskDto>> getAllTasks() {
        logger.info("Received request to get all tasks");
        
        try {
            List<task> tasks = taskService.getAllTasks();
            List<TaskDto> taskDtos = tasks.stream()
                    .map(taskMapper::toDto)
                    .collect(Collectors.toList());
            
            logger.info("Returning {} tasks", taskDtos.size());
            return ResponseEntity.ok(taskDtos);
        } catch (Exception e) {
            logger.error("Failed to retrieve all tasks", e);
            throw e;
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskDto> getTaskById(@PathVariable Long id) {
        logger.info("Received request to get task with ID: {}", id);
        
        return taskService.getTaskById(id)
                .map(task -> {
                    logger.info("Found task with ID: {}", id);
                    return ResponseEntity.ok(taskMapper.toDto(task));
                })
                .orElseGet(() -> {
                    logger.warn("Task not found with ID: {}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDto> updateTask(@PathVariable Long id, @Valid @RequestBody TaskDto taskDto) {
        logger.info("Received request to update task with ID: {}", id);
        
        try {
            task taskDetails = taskMapper.toEntity(taskDto);
            task updatedTask = taskService.updateTask(id, taskDetails);
            TaskDto responseDto = taskMapper.toDto(updatedTask);
            
            logger.info("Successfully updated task with ID: {}", id);
            return ResponseEntity.ok(responseDto);
        } catch (Exception e) {
            logger.error("Failed to update task with ID: {}", id, e);
            throw e;
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        logger.info("Received request to delete task with ID: {}", id);
        
        try {
            taskService.deleteTask(id);
            logger.info("Successfully deleted task with ID: {}", id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("Failed to delete task with ID: {}", id, e);
            throw e;
        }
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TaskDto>> getTasksByStatus(@PathVariable TaskStatus status) {
        logger.info("Received request to get tasks with status: {}", status);
        
        try {
            List<task> tasks = taskService.getTasksByStatus(status);
            List<TaskDto> taskDtos = tasks.stream()
                    .map(taskMapper::toDto)
                    .collect(Collectors.toList());
            
            logger.info("Found {} tasks with status: {}", taskDtos.size(), status);
            return ResponseEntity.ok(taskDtos);
        } catch (Exception e) {
            logger.error("Failed to retrieve tasks with status: {}", status, e);
            throw e;
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<TaskDto>> searchTasksByTitle(@RequestParam String title) {
        logger.info("Received request to search tasks with title containing: {}", title);
        
        try {
            List<task> tasks = taskService.getTasksByTitleContaining(title);
            List<TaskDto> taskDtos = tasks.stream()
                    .map(taskMapper::toDto)
                    .collect(Collectors.toList());
            
            logger.info("Found {} tasks matching title: {}", taskDtos.size(), title);
            return ResponseEntity.ok(taskDtos);
        } catch (Exception e) {
            logger.error("Failed to search tasks with title: {}", title, e);
            throw e;
        }
    }

    @GetMapping("/due-before/{date}")
    public ResponseEntity<List<TaskDto>> getTasksDueBefore(@PathVariable String date) {
        logger.info("Received request to get tasks due before: {}", date);
        
        try {
            LocalDate dueDate = LocalDate.parse(date);
            List<task> tasks = taskService.getTasksDueBefore(dueDate);
            List<TaskDto> taskDtos = tasks.stream()
                    .map(taskMapper::toDto)
                    .collect(Collectors.toList());
            
            logger.info("Found {} tasks due before: {}", taskDtos.size(), date);
            return ResponseEntity.ok(taskDtos);
        } catch (Exception e) {
            logger.error("Failed to retrieve tasks due before: {}", date, e);
            throw e;
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskDto> updateTaskStatus(@PathVariable Long id, @RequestBody TaskStatus status) {
        logger.info("Received request to update status for task ID: {} to: {}", id, status);
        
        try {
            task updatedTask = taskService.updateTaskStatus(id, status);
            TaskDto responseDto = taskMapper.toDto(updatedTask);
            
            logger.info("Successfully updated status for task ID: {} to: {}", id, status);
            return ResponseEntity.ok(responseDto);
        } catch (Exception e) {
            logger.error("Failed to update status for task ID: {} to: {}", id, status, e);
            throw e;
        }
    }
}
