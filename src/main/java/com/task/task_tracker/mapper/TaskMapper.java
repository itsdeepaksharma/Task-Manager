package com.task.task_tracker.mapper;

import com.task.task_tracker.dto.TaskDto;
import com.task.task_tracker.entity.task;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor
public class TaskMapper {

    public TaskDto toDto(task task) {
        return TaskDto.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .dueDate(task.getDueDate())
                .createdAt(task.getCreatedAt() != null ? task.getCreatedAt().toLocalDate() : null)
                .updatedAt(task.getUpdatedAt() != null ? task.getUpdatedAt().toLocalDate() : null)
                .build();
    }

    public task toEntity(TaskDto dto) {
        task task = new task();
        task.setId(dto.getId());
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setStatus(dto.getStatus());
        task.setDueDate(dto.getDueDate());
        return task;
    }
}
