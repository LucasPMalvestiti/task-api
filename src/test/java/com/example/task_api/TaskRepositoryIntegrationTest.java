package com.example.task_api;

import com.example.task_api.data.Task;
import com.example.task_api.repositories.TaskRepository;
import com.example.task_api.services.TaskService;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class TaskRepositoryIntegrationTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskService taskService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldGenerateIdWhenSavingTask() {
        Task task = taskRepository.save(new Task("Integration Test"));
        assertNotNull(task.getId());
    }

    @Test
    void shouldPersistTaskDescription() {
        Task task = taskRepository.save(new Task("Study Java", "Review Collections"));
        entityManager.flush();
        entityManager.clear();
        Optional<Task> savedTask = taskRepository.findById(task.getId());
        assertTrue(savedTask.isPresent());
        assertEquals("Study Java", savedTask.get().getTitle());
        assertEquals("Review Collections", savedTask.get().getDescription());
    }

    @Test
    void shouldFindSavedTaskById() {
        Task task = taskRepository.save(new Task("Learn JPA"));
        entityManager.flush();
        entityManager.clear();
        Optional<Task> savedTask = taskRepository.findById(task.getId());
        assertTrue(savedTask.isPresent());
        assertEquals("Learn JPA", savedTask.get().getTitle());
    }

    @Test
    void shouldUpdateSavedTask() {
        Task task = taskRepository.save(new Task("Study Java"));
        task.setTitle("Learn Spring Boot");
        task = taskRepository.save(task);
        Optional<Task> updatedTask = taskRepository.findById(task.getId());
        assertTrue(updatedTask.isPresent());
        assertEquals("Learn Spring Boot", updatedTask.get().getTitle());
    }

    @Test
    void shouldPersistTaskCompletionStatusUpdate() {
        Task task = taskRepository.save(new Task("Study Java"));
        assertFalse(task.isCompleted());
        taskService.updateTaskStatus(task.getId(), true);
        entityManager.flush();
        entityManager.clear();
        Optional<Task> updatedTask = taskRepository.findById(task.getId());
        assertTrue(updatedTask.isPresent());
        assertTrue(updatedTask.get().isCompleted());
    }

    @Test
    void shouldDeleteSavedTask() {
        Long taskId = taskRepository.save(new Task("Delete me")).getId();
        taskRepository.deleteById(taskId);
        Optional<Task> task = taskRepository.findById(taskId);
        assertFalse(task.isPresent());

    }
}
