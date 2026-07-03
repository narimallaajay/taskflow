package com.taskmanager.config;

import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, TaskRepository taskRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByUsername("demo")) {
            return;
        }

        User demo = User.builder()
                .username("demo")
                .password(passwordEncoder.encode("password123"))
                .fullName("Demo User")
                .role("ROLE_USER")
                .build();
        userRepository.save(demo);

        taskRepository.save(Task.builder()
                .title("Set up development environment")
                .description("Install JDK, Node, and Docker")
                .status(Task.TaskStatus.DONE)
                .priority(Task.TaskPriority.HIGH)
                .dueDate(LocalDate.now().minusDays(2))
                .user(demo)
                .build());

        taskRepository.save(Task.builder()
                .title("Build REST API")
                .description("Implement CRUD endpoints with Spring Boot")
                .status(Task.TaskStatus.IN_PROGRESS)
                .priority(Task.TaskPriority.HIGH)
                .dueDate(LocalDate.now().plusDays(1))
                .user(demo)
                .build());

        taskRepository.save(Task.builder()
                .title("Design React dashboard")
                .description("Kanban board with drag-and-drop feel")
                .status(Task.TaskStatus.TODO)
                .priority(Task.TaskPriority.MEDIUM)
                .dueDate(LocalDate.now().plusDays(5))
                .user(demo)
                .build());
    }
}
