package com.siroplan.backend.dto;

import com.siroplan.backend.model.Priority;
import com.siroplan.backend.model.TaskStatus;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskResponseDTO {
    private UUID id;
    private String title;
    private String description;
    private UUID projectId;
    private String assignee;
    private LocalDate deadline;
    private Priority priority;
    private TaskStatus status;
    private List<SubTaskResponseDTO> subTasks;
    private LocalDateTime updatedAt;
}