package com.task.task_tracker.Repository;

import com.task.task_tracker.entity.task;
import com.task.task_tracker.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<task, Long> {
    
    List<task> findByStatus(TaskStatus status);
    List<task> findByTitleContainingIgnoreCase(String title);
    List<task> findByDueDateBefore(LocalDate date);
}
