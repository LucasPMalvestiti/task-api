package com.example.task_api.dto;

import jakarta.validation.constraints.NotNull;

public class UpdateTaskStatusRequest {

    public UpdateTaskStatusRequest() {
    }

    @NotNull
    private Boolean completed;

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }
}
