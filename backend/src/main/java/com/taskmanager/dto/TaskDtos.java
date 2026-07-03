package com.taskmanager.dto;

import com.taskmanager.entity.Task;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.time.LocalDate;

public class TaskDtos {

    public record TaskRequest(
            @NotBlank String title,
            String description,
            Task.TaskStatus status,
            Task.TaskPriority priority,
            LocalDate dueDate
    ) {}

    public record TaskResponse(
            Long id,
            String title,
            String description,
            Task.TaskStatus status,
            Task.TaskPriority priority,
            LocalDate dueDate,
            Instant createdAt,
            Instant updatedAt
    ) {
        public static TaskResponse from(Task t) {
            return new TaskResponse(
                    t.getId(), t.getTitle(), t.getDescription(),
                    t.getStatus(), t.getPriority(), t.getDueDate(),
                    t.getCreatedAt(), t.getUpdatedAt()
            );
        }
    }

    public record TaskStats(
            long total,
            long todo,
            long inProgress,
            long done
    ) {}
}
