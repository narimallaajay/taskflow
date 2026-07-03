package com.taskmanager.controller;

import com.taskmanager.dto.TaskDtos.*;
import com.taskmanager.entity.Task;
import com.taskmanager.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Tasks", description = "CRUD operations for tasks (scoped to the authenticated user)")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    @Operation(summary = "List tasks (paginated, optional status filter)")
    public Page<TaskResponse> list(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(required = false) Task.TaskStatus status,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return taskService.list(user.getUsername(), status, pageable);
    }

    @GetMapping("/stats")
    @Operation(summary = "Get task statistics for the current user")
    public TaskStats stats(@AuthenticationPrincipal UserDetails user) {
        return taskService.stats(user.getUsername());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single task by id")
    public TaskResponse get(@AuthenticationPrincipal UserDetails user, @PathVariable Long id) {
        return taskService.get(user.getUsername(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new task")
    public TaskResponse create(@AuthenticationPrincipal UserDetails user,
                               @Valid @RequestBody TaskRequest request) {
        return taskService.create(user.getUsername(), request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing task")
    public TaskResponse update(@AuthenticationPrincipal UserDetails user,
                               @PathVariable Long id,
                               @Valid @RequestBody TaskRequest request) {
        return taskService.update(user.getUsername(), id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a task")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserDetails user, @PathVariable Long id) {
        taskService.delete(user.getUsername(), id);
        return ResponseEntity.noContent().build();
    }
}
