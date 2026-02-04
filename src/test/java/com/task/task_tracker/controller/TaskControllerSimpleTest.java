package com.task.task_tracker.controller;

import com.task.task_tracker.dto.TaskDto;
import com.task.task_tracker.entity.TaskStatus;
import com.task.task_tracker.entity.task;
import com.task.task_tracker.mapper.TaskMapper;
import com.task.task_tracker.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TaskControllerSimpleTest {

    @Mock
    private TaskService taskService;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskController taskController;

    private TaskDto testTaskDto;
    private task testTask;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        testTask = new task();
        testTask.setId(1L);
        testTask.setTitle("Test Task");
        testTask.setDescription("Test Description");
        testTask.setStatus(TaskStatus.PENDING);
        testTask.setDueDate(LocalDate.now().plusDays(7));
        
        testTaskDto = TaskDto.builder()
                .id(1L)
                .title("Test Task")
                .description("Test Description")
                .status(TaskStatus.PENDING)
                .dueDate(LocalDate.now().plusDays(7))
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .build();
    }

    @Test
    void getAllTasks_ShouldReturnListOfTasks() {
        List<task> tasks = Arrays.asList(testTask);
        when(taskService.getAllTasks()).thenReturn(tasks);
        when(taskMapper.toDto(testTask)).thenReturn(testTaskDto);

        ResponseEntity<List<TaskDto>> response = taskController.getAllTasks();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(taskService, times(1)).getAllTasks();
        verify(taskMapper, times(1)).toDto(testTask);
    }

    @Test
    void getTaskById_ExistingId_ShouldReturnTask() {
        when(taskService.getTaskById(1L)).thenReturn(Optional.of(testTask));
        when(taskMapper.toDto(testTask)).thenReturn(testTaskDto);

        ResponseEntity<TaskDto> response = taskController.getTaskById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(taskService, times(1)).getTaskById(1L);
        verify(taskMapper, times(1)).toDto(testTask);
    }

    @Test
    void getTaskById_NonExistingId_ShouldReturnNotFound() {
        when(taskService.getTaskById(999L)).thenReturn(Optional.empty());

        ResponseEntity<TaskDto> response = taskController.getTaskById(999L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(taskService, times(1)).getTaskById(999L);
    }

    @Test
    void deleteTask_ShouldReturnNoContent() {
        doNothing().when(taskService).deleteTask(1L);

        ResponseEntity<Void> response = taskController.deleteTask(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(taskService, times(1)).deleteTask(1L);
    }

    @Test
    void getTasksByStatus_ShouldReturnTasksWithStatus() {






        List<task> tasks = Arrays.asList(testTask);
        when(taskService.getTasksByStatus(TaskStatus.PENDING)).thenReturn(tasks);
        when(taskMapper.toDto(testTask)).thenReturn(testTaskDto);

        ResponseEntity<List<TaskDto>> response = taskController.getTasksByStatus(TaskStatus.PENDING);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(taskService, times(1)).getTasksByStatus(TaskStatus.PENDING);
        verify(taskMapper, times(1)).toDto(testTask);
    }

    @Test
    void searchTasksByTitle_ShouldReturnMatchingTasks() {
        List<task> tasks = Arrays.asList(testTask);
        when(taskService.getTasksByTitleContaining("test")).thenReturn(tasks);
        when(taskMapper.toDto(testTask)).thenReturn(testTaskDto);

        ResponseEntity<List<TaskDto>> response = taskController.searchTasksByTitle("test");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(taskService, times(1)).getTasksByTitleContaining("test");
        verify(taskMapper, times(1)).toDto(testTask);
    }

    @Test
    void getTasksDueBefore_ShouldReturnTasksDueBeforeDate() {
        String date = LocalDate.now().plusDays(10).toString();
        List<task> tasks = Arrays.asList(testTask);
        when(taskService.getTasksDueBefore(any(LocalDate.class))).thenReturn(tasks);
        when(taskMapper.toDto(testTask)).thenReturn(testTaskDto);

        ResponseEntity<List<TaskDto>> response = taskController.getTasksDueBefore(date);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(taskService, times(1)).getTasksDueBefore(any(LocalDate.class));
        verify(taskMapper, times(1)).toDto(testTask);
    }
}
