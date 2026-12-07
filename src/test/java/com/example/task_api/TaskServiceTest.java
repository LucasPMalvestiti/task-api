package com.example.task_api;

import com.example.task_api.data.Task;
import com.example.task_api.repositories.TaskRepository;
import com.example.task_api.services.TaskService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;
    private TaskService taskService;

    @BeforeEach
    public void setUp() {
        taskService = new TaskService(taskRepository);
    }

    @Test
    void shouldStartWithNoTask() {
        when(taskRepository.findAll()).thenReturn(Collections.emptyList());
        assertTrue(taskService.getTasks().isEmpty());
    }

    @Test
    void shouldCreateTaskSuccessfully() {
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Task task = taskService.createTask("Study Java");
        assertNotNull(task);
        assertEquals("Study Java", task.getTitle());
        assertFalse(task.isCompleted());
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void shouldCreateTaskWithDescription() {
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task task = taskService.createTask("Study Java", "Review Collections");

        assertEquals("Study Java", task.getTitle());
        assertEquals("Review Collections", task.getDescription());
        assertFalse(task.isCompleted());
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void shouldCreateTaskWithoutDescription() {
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task task = taskService.createTask("Study Java");

        assertEquals("Study Java", task.getTitle());
        assertNull(task.getDescription());
        assertFalse(task.isCompleted());
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void shouldRejectBlankTaskTitle() {
        assertThrows(IllegalArgumentException.class, () -> taskService.createTask(""));
        assertThrows(IllegalArgumentException.class, () -> taskService.createTask("  "));
        assertThrows(IllegalArgumentException.class, () -> taskService.createTask(null));
        verifyNoInteractions(taskRepository);
    }

    @Test
    void shouldFindTaskById() {
        Task task = new Task("Study Java");
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        Optional<Task> retrievedTask = taskService.getTaskById(1L);

        assertTrue(retrievedTask.isPresent());
        assertEquals("Study Java", retrievedTask.get().getTitle());
        verify(taskRepository).findById(1L);
    }

    @Test
    void shouldReturnEmptyWhenTaskDoesNotExist() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Task> retrievedTask = taskService.getTaskById(999L);

        assertNotNull(retrievedTask);
        verify(taskRepository).findById(999L);
    }

    @Test
    void shouldUpdateTaskSuccessfully() {
        Task task = new Task("Study Java");
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        Optional<Task> updatedTask = taskService.updateTaskTitle(1L, "Learn Spring Boot");

        assertTrue(updatedTask.isPresent());
        assertEquals("Learn Spring Boot", updatedTask.get().getTitle());
        verify(taskRepository).findById(1L);
    }

    @Test
    void shouldUpdateTaskWithUnknownId() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Task> updatedTask = taskService.updateTaskTitle(999L, "Learn Spring Boot");

        assertFalse(updatedTask.isPresent());
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void shouldUpdateTaskWithBlankTitle() {
        assertThrows(IllegalArgumentException.class, () -> taskService.updateTaskTitle(1, ""));
        assertThrows(IllegalArgumentException.class, () -> taskService.updateTaskTitle(1, "  "));
        assertThrows(IllegalArgumentException.class, () -> taskService.updateTaskTitle(1, null));
        verifyNoInteractions(taskRepository);
    }

    @Test
    void shouldUpdateTaskStatusSuccessfully() {
        Task task = new Task("Study Java");
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        assertFalse(task.isCompleted());

        Optional<Task> updatedTask = taskService.updateTaskStatus(1L, true);

        assertTrue(updatedTask.isPresent());
        assertTrue(updatedTask.get().isCompleted());
        verify(taskRepository).findById(1L);
    }

    @Test
    void shouldUpdateTaskStatusWithUnknownId() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Task> updatedTask = taskService.updateTaskStatus(999L, true);

        assertFalse(updatedTask.isPresent());
        verify(taskRepository).findById(999L);
    }

    @Test
    void shouldUpdateTaskWithNullStatus() {
        assertThrows(IllegalArgumentException.class, () -> taskService.updateTaskStatus(1, null));
        verifyNoInteractions(taskRepository);
    }

    @Test
    void shouldUpdateTaskAlreadyCompletedTask() {
        Task task = new Task("Study Java");
        task.setCompleted(true);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        Optional<Task> updatedTask = taskService.updateTaskStatus(1L, true);
        assertTrue(updatedTask.isPresent());
        assertTrue(updatedTask.get().isCompleted());
    }

    @Test
    void shouldDeleteExistingTask() {
        when(taskRepository.existsById(1L)).thenReturn(true);

        boolean result = taskService.deleteTask(1L);

        assertTrue(result);
        verify(taskRepository).existsById(1L);
        verify(taskRepository).deleteById(1L);
    }

    @Test
    void shouldReturnFalseWhenDeletingUnknownTask() {
        when(taskRepository.existsById(999L)).thenReturn(false);

        boolean result = taskService.deleteTask(999L);

        assertFalse(result);
        verify(taskRepository).existsById(999L);
        verify(taskRepository, never()).deleteById(anyLong());
    }
}
