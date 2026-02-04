package com.task.task_tracker.service;

import com.task.task_tracker.entity.task;
import com.task.task_tracker.entity.TaskStatus;
import com.task.task_tracker.Repository.TaskRepository;
import com.task.task_tracker.exception.TaskNotFoundException;
import com.task.task_tracker.exception.TaskValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TaskServiceImpl implements TaskService {

    private static final Logger logger = LoggerFactory.getLogger(TaskServiceImpl.class);

    @Autowired
    private TaskRepository taskRepository;

    @Override
    public task createTask(task task) {
        logger.info("Creating new task with title: {}", task.getTitle());
        
        if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            logger.warn("Attempted to create task with null or empty title");
            throw new TaskValidationException("Task title cannot be null or empty");
        }
        
        try {
            task createdTask = taskRepository.save(task);
            logger.info("Successfully created task with ID: {}", createdTask.getId());
            return createdTask;
        } catch (Exception e) {
            logger.error("Failed to create task with title: {}", task.getTitle(), e);
            throw e;
        }
    }

    @Override
    public Optional<task> getTaskById(Long id) {
        logger.debug("Fetching task with ID: {}", id);
        Optional<task> task = taskRepository.findById(id);
        if (task.isPresent()) {
            logger.debug("Found task with ID: {}", id);
        } else {
            logger.warn("Task not found with ID: {}", id);
        }
        return task;
    }

    @Override
    public List<task> getAllTasks() {
        logger.debug("Fetching all tasks");
        List<task> tasks = taskRepository.findAll();
        logger.info("Retrieved {} tasks from database", tasks.size());
        return tasks;
    }

    @Override
    public task updateTask(Long id, task taskDetails) {
        logger.info("Updating task with ID: {}", id);
        
        Optional<task> optionalTask = taskRepository.findById(id);
        if (optionalTask.isPresent()) {
            task existingTask = optionalTask.get();
            logger.debug("Current task title: {}, new title: {}", existingTask.getTitle(), taskDetails.getTitle());
            
            existingTask.setTitle(taskDetails.getTitle());
            existingTask.setDescription(taskDetails.getDescription());
            existingTask.setStatus(taskDetails.getStatus());
            existingTask.setDueDate(taskDetails.getDueDate());
            
            try {
                task updatedTask = taskRepository.save(existingTask);
                logger.info("Successfully updated task with ID: {}", id);
                return updatedTask;
            } catch (Exception e) {
                logger.error("Failed to update task with ID: {}", id, e);
                throw e;
            }
        }
        logger.warn("Task not found for update with ID: {}", id);
        throw new TaskNotFoundException(id);
    }

    @Override
    public void deleteTask(Long id) {
        logger.info("Attempting to delete task with ID: {}", id);
        
        if (taskRepository.existsById(id)) {
            try {
                taskRepository.deleteById(id);
                logger.info("Successfully deleted task with ID: {}", id);
            } catch (Exception e) {
                logger.error("Failed to delete task with ID: {}", id, e);
                throw e;
            }
        } else {
            logger.warn("Task not found for deletion with ID: {}", id);
            throw new TaskNotFoundException(id);
        }
    }

    @Override
    public List<task> getTasksByStatus(TaskStatus status) {
        logger.debug("Fetching tasks with status: {}", status);
        List<task> tasks = taskRepository.findByStatus(status);
        logger.info("Found {} tasks with status: {}", tasks.size(), status);
        return tasks;
    }

    @Override
    public List<task> getTasksByTitleContaining(String title) {
        logger.debug("Searching tasks containing title: {}", title);
        List<task> tasks = taskRepository.findByTitleContainingIgnoreCase(title);
        logger.info("Found {} tasks containing title: {}", tasks.size(), title);
        return tasks;
    }

    @Override
    public List<task> getTasksDueBefore(LocalDate date) {
        logger.debug("Fetching tasks due before: {}", date);
        List<task> tasks = taskRepository.findByDueDateBefore(date);
        logger.info("Found {} tasks due before: {}", tasks.size(), date);
        return tasks;
    }

    @Override
    public task updateTaskStatus(Long id, TaskStatus status) {
        logger.info("Updating status for task ID: {} to: {}", id, status);
        
        Optional<task> optionalTask = taskRepository.findById(id);
        if (optionalTask.isPresent()) {
            task existingTask = optionalTask.get();
            logger.debug("Current status: {}, new status: {}", existingTask.getStatus(), status);
            
            existingTask.setStatus(status);
            
            try {
                task updatedTask = taskRepository.save(existingTask);
                logger.info("Successfully updated status for task ID: {} to: {}", id, status);
                return updatedTask;
            } catch (Exception e) {
                logger.error("Failed to update status for task ID: {}", id, e);
                throw e;
            }
        }
        logger.warn("Task not found for status update with ID: {}", id);
        throw new TaskNotFoundException(id);
    }
}
