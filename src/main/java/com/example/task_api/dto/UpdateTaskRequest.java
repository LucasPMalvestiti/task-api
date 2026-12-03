package com.example.task_api.dto;

import jakarta.validation.constraints.NotBlank;

public class UpdateTaskRequest {

    public UpdateTaskRequest() {
    }

    @NotBlank(message = "Task title must not be blank")
    private String title;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
