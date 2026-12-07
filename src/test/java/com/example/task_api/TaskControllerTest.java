package com.example.task_api;

import com.example.task_api.data.Task;
import com.example.task_api.repositories.TaskRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void shouldReturnOkWhenGettingTasks() throws Exception {
        mockMvc.perform(get("/tasks")).andExpect(status().isOk());
    }

    @Test
    void shouldReturnTaskJsonWhenGettingById() throws Exception {
        Task task = taskRepository.save(new Task("Study Java", "Review Collections"));
        mockMvc.perform(get("/tasks/{id}", task.getId()))
                .andExpect(jsonPath("$.id").value(task.getId()))
                .andExpect(jsonPath("$.title").value("Study Java"))
                .andExpect(jsonPath("$.description").value("Review Collections"))
                .andExpect(jsonPath("$.completed").value(false))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnNotFoundWhenTaskDoesNotExist() throws Exception {
        mockMvc.perform(get("/tasks/{id}", 99999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldCreateTaskWithValidRequest() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "Study Java",
                                    "description": "Review Collections"
                                }
                                """))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Study Java"))
                .andExpect(jsonPath("$.description").value("Review Collections"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    void shouldRejectPostWithBlankTitle() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "title": "",
                                    "description": "Review Collections"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectPostWithDescriptionTooLong() throws Exception {
        String description = "a".repeat(501);
        String json = """
        {
            "title": "Study Java",
            "description": "%s"
        }
        """.formatted(description);

        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldUpdateTaskTitleWithValidRequest() throws Exception {
        Task task = taskRepository.save(new Task("Study Java", "Review Collections"));
        mockMvc.perform(patch("/tasks/{id}", task.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "title": "Learn Spring Boot"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(task.getId()))
                .andExpect(jsonPath("$.title").value("Learn Spring Boot"))
                .andExpect(jsonPath("$.description").value("Review Collections"));
    }

    @Test
    void shouldUpdateTaskStatusWithValidRequest() throws Exception {
        Task task = taskRepository.save(new Task("Study Java"));
        mockMvc.perform(patch("/tasks/{id}/completion", task.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "completed": true
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(task.getId()))
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void shouldUpdateStatusOfNonExistentTask() throws Exception {
        mockMvc.perform(patch("/tasks/{id}/completion", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "completed": true
                        }
                        """))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateTaskStatusWithBlankStatus() throws Exception {
        Task task = taskRepository.save(new Task("Study Java"));
        mockMvc.perform(patch("/tasks/{id}/completion", task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldUpdateTaskStatusWithNullStatus() throws Exception {
        Task task = taskRepository.save(new Task("Study Java"));
        mockMvc.perform(patch("/tasks/{id}/completion", task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "completed": null
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldUpdateTaskStatusToIncomplete() throws Exception {
        Task task = taskRepository.save(new Task("Study Java"));
        task.setCompleted(true);
        mockMvc.perform(patch("/tasks/{id}/completion", task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "completed": false
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(task.getId()))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingUnknownTask() throws Exception {
        mockMvc.perform(patch("/tasks/{id}", 999999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "title": "Learn Spring Boot"
                        }
                        """))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnBadRequestWhenTitleIsBlank() throws Exception {
        Task task = taskRepository.save(new Task("Study Java", "Review Collections"));
        mockMvc.perform(patch("/tasks/{id}", task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "title": ""
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldDeleteExistingTask() throws Exception {
        Long id = taskRepository.save(new Task("Study Java", "Review Collections")).getId();
        mockMvc.perform(delete("/tasks/{id}", id))
                .andExpect(status().isNoContent());
        assertFalse(taskRepository.existsById(id));
    }

    @Test
    void shouldReturnNotFoundWhenDeletingUnknownTask() throws Exception {
        mockMvc.perform(delete("/tasks/{id}", 99999))
                .andExpect(status().isNotFound());
    }

}
