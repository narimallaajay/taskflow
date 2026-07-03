package com.taskmanager.service;

import com.taskmanager.dto.TaskDtos.*;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    private User currentUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> list(String username, Task.TaskStatus status, Pageable pageable) {
        User user = currentUser(username);
        Page<Task> tasks = (status == null)
                ? taskRepository.findByUser(user, pageable)
                : taskRepository.findByUserAndStatus(user, status, pageable);
        return tasks.map(TaskResponse::from);
    }

    @Transactional(readOnly = true)
    public TaskResponse get(String username, Long id) {
        User user = currentUser(username);
        Task task = taskRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));
        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse create(String username, TaskRequest req) {
        User user = currentUser(username);
        Task task = Task.builder()
                .title(req.title())
                .description(req.description())
                .status(req.status() != null ? req.status() : Task.TaskStatus.TODO)
                .priority(req.priority() != null ? req.priority() : Task.TaskPriority.MEDIUM)
                .dueDate(req.dueDate())
                .user(user)
                .build();
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse update(String username, Long id, TaskRequest req) {
        User user = currentUser(username);
        Task task = taskRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));

        task.setTitle(req.title());
        task.setDescription(req.description());
        if (req.status() != null) task.setStatus(req.status());
        if (req.priority() != null) task.setPriority(req.priority());
        task.setDueDate(req.dueDate());

        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void delete(String username, Long id) {
        User user = currentUser(username);
        Task task = taskRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));
        taskRepository.delete(task);
    }

    @Transactional(readOnly = true)
    public TaskStats stats(String username) {
        User user = currentUser(username);
        return new TaskStats(
                taskRepository.countByUser(user),
                taskRepository.countByUserAndStatus(user, Task.TaskStatus.TODO),
                taskRepository.countByUserAndStatus(user, Task.TaskStatus.IN_PROGRESS),
                taskRepository.countByUserAndStatus(user, Task.TaskStatus.DONE)
        );
    }
}
