package com.siroplan.backend.dto;

import com.siroplan.backend.model.Priority;
import com.siroplan.backend.model.TaskStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TaskRequestDTO {

    @NotBlank(message = "Title is required")
    @Size(min = 9, max = 150)
    private String title;

    @NotBlank(message = "Description is required")
    @Size(min = 16)
    private String description;

    @NotNull(message = "Project ID is required")
    private UUID projectId;

    @NotBlank(message = "Assignee is required")
    @Size(min = 9, max = 100)
    private String assignee;

    @NotNull(message = "Deadline is required")
    private LocalDate deadline;

    @NotNull(message = "Priority is required")
    private Priority priority;

    private TaskStatus status;

    @Valid
    private List<SubTaskRequestDTO> subTasks = new ArrayList<>();
}