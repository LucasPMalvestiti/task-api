package com.example.task_api.services;

import com.example.task_api.data.Task;
import com.example.task_api.repositories.TaskRepository;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task createTask(String title, String description) {
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Task title must not be blank");
        return taskRepository.save(new Task(title, description));
    }

    public Task createTask(String title) {
        return createTask(title, null);
    }

    public List<Task> getTasks() {
        return taskRepository.findAll();
    }

    public Optional<Task> getTaskById(long id) {
        return taskRepository.findById(id);
    }

    @Transactional
    public Optional<Task> updateTaskTitle(long id, String title) {
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Task title must not be blank");
        return taskRepository.findById(id).map(task -> {
            task.setTitle(title);
            return task;
        });
    }

    @Transactional
    public Optional<Task> updateTaskStatus(long id, Boolean status) {
        if (status == null)
            throw new IllegalArgumentException("Task completion status must not be null");
        return taskRepository.findById(id).map(task -> {
            if (status != task.isCompleted())
                task.setCompleted(status);
            return task;
        });
    }

    public boolean deleteTask(long id) {
        if (!taskRepository.existsById(id))
            return false;
        taskRepository.deleteById(id);
        return true;
    }
}
