package com.taskmanager.repository;

import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Page<Task> findByUser(User user, Pageable pageable);
    Page<Task> findByUserAndStatus(User user, Task.TaskStatus status, Pageable pageable);
    Optional<Task> findByIdAndUser(Long id, User user);
    long countByUser(User user);
    long countByUserAndStatus(User user, Task.TaskStatus status);
}
