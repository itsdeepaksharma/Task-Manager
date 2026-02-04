package com.task.task_tracker.service;

import com.task.task_tracker.entity.task;
import com.task.task_tracker.entity.TaskStatus;
import com.task.task_tracker.Repository.TaskRepository;
import com.task.task_tracker.exception.TaskNotFoundException;
import com.task.task_tracker.exception.TaskValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TaskServiceImplSimpleTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        testTask = new task();
        testTask.setId(1L);
        testTask.setTitle("Test Task");
        testTask.setDescription("Test Description");
        testTask.setStatus(TaskStatus.PENDING);
        testTask.setDueDate(LocalDate.now().plusDays(7));
        testTask.setCreatedAt(LocalDateTime.now());
        testTask.setUpdatedAt(LocalDateTime.now());
    }

    private task testTask;

    @Test
    void createTask_ValidTask_ShouldReturnCreatedTask() {
        when(taskRepository.save(any(task.class))).thenReturn(testTask);

        task result = taskService.createTask(testTask);

        assertNotNull(result);
        assertEquals("Test Task", result.getTitle());
        verify(taskRepository, times(1)).save(testTask);
    }

    @Test
    void createTask_NullTitle_ShouldThrowTaskValidationException() {
        testTask.setTitle(null);

        assertThrows(TaskValidationException.class, () -> taskService.createTask(testTask));
        verify(taskRepository, never()).save(any());
    }

    @Test
    void createTask_EmptyTitle_ShouldThrowTaskValidationException() {
        testTask.setTitle("");

        assertThrows(TaskValidationException.class, () -> taskService.createTask(testTask));
        verify(taskRepository, never()).save(any());
    }

    @Test
    void getTaskById_ExistingId_ShouldReturnTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));

        Optional<task> result = taskService.getTaskById(1L);

        assertTrue(result.isPresent());
        assertEquals("Test Task", result.get().getTitle());
        verify(taskRepository, times(1)).findById(1L);
    }

    @Test
    void getTaskById_NonExistingId_ShouldReturnEmpty() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<task> result = taskService.getTaskById(999L);

        assertFalse(result.isPresent());
        verify(taskRepository, times(1)).findById(999L);
    }

    @Test
    void getAllTasks_ShouldReturnAllTasks() {
        List<task> tasks = Arrays.asList(testTask);
        when(taskRepository.findAll()).thenReturn(tasks);

        List<task> result = taskService.getAllTasks();

        assertEquals(1, result.size());
        assertEquals("Test Task", result.get(0).getTitle());
        verify(taskRepository, times(1)).findAll();
    }

    @Test
    void updateTask_ExistingId_ShouldReturnUpdatedTask() {
        task updatedTask = new task();
        updatedTask.setTitle("Updated Task");
        updatedTask.setDescription("Updated Description");
        updatedTask.setStatus(TaskStatus.COMPLETED);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(task.class))).thenReturn(updatedTask);

        task result = taskService.updateTask(1L, updatedTask);

        assertNotNull(result);
        verify(taskRepository, times(1)).findById(1L);
        verify(taskRepository, times(1)).save(any(task.class));
    }

    @Test
    void updateTask_NonExistingId_ShouldThrowTaskNotFoundException() {
        task updatedTask = new task();
        updatedTask.setTitle("Updated Task");

        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.updateTask(999L, updatedTask));
        verify(taskRepository, times(1)).findById(999L);
        verify(taskRepository, never()).save(any());
    }

    @Test
    void deleteTask_ExistingId_ShouldDeleteTask() {
        when(taskRepository.existsById(1L)).thenReturn(true);

        taskService.deleteTask(1L);

        verify(taskRepository, times(1)).existsById(1L);
        verify(taskRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteTask_NonExistingId_ShouldThrowTaskNotFoundException() {
        when(taskRepository.existsById(999L)).thenReturn(false);

        assertThrows(TaskNotFoundException.class, () -> taskService.deleteTask(999L));
        verify(taskRepository, times(1)).existsById(999L);
        verify(taskRepository, never()).deleteById(any());
    }

    @Test
    void getTasksByStatus_ShouldReturnTasksWithStatus() {
        List<task> tasks = Arrays.asList(testTask);
        when(taskRepository.findByStatus(TaskStatus.PENDING)).thenReturn(tasks);

        List<task> result = taskService.getTasksByStatus(TaskStatus.PENDING);

        assertEquals(1, result.size());
        assertEquals(TaskStatus.PENDING, result.get(0).getStatus());
        verify(taskRepository, times(1)).findByStatus(TaskStatus.PENDING);
    }

    @Test
    void getTasksByTitleContaining_ShouldReturnMatchingTasks() {
        List<task> tasks = Arrays.asList(testTask);
        when(taskRepository.findByTitleContainingIgnoreCase("test")).thenReturn(tasks);

        List<task> result = taskService.getTasksByTitleContaining("test");

        assertEquals(1, result.size());
        assertTrue(result.get(0).getTitle().toLowerCase().contains("test"));
        verify(taskRepository, times(1)).findByTitleContainingIgnoreCase("test");
    }

    @Test
    void getTasksDueBefore_ShouldReturnTasksDueBeforeDate() {
        LocalDate date = LocalDate.now().plusDays(10);
        List<task> tasks = Arrays.asList(testTask);
        when(taskRepository.findByDueDateBefore(date)).thenReturn(tasks);

        List<task> result = taskService.getTasksDueBefore(date);

        assertEquals(1, result.size());
        verify(taskRepository, times(1)).findByDueDateBefore(date);
    }

    @Test
    void updateTaskStatus_ExistingId_ShouldUpdateStatus() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(task.class))).thenReturn(testTask);

        task result = taskService.updateTaskStatus(1L, TaskStatus.COMPLETED);

        assertNotNull(result);
        verify(taskRepository, times(1)).findById(1L);
        verify(taskRepository, times(1)).save(any(task.class));
    }

    @Test
    void updateTaskStatus_NonExistingId_ShouldThrowTaskNotFoundException() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.updateTaskStatus(999L, TaskStatus.COMPLETED));
        verify(taskRepository, times(1)).findById(999L);
        verify(taskRepository, never()).save(any());
    }
}
