package com.siroplan.backend.service;

import com.siroplan.backend.dto.SubTaskResponseDTO;
import com.siroplan.backend.dto.TaskRequestDTO;
import com.siroplan.backend.dto.TaskResponseDTO;
import com.siroplan.backend.dto.TaskStatusUpdateDTO;

import java.util.List;
import java.util.UUID;

public interface TaskService {
    List<TaskResponseDTO> getAllTasks();
    TaskResponseDTO getTaskById(UUID id);
    TaskResponseDTO createTask(TaskRequestDTO dto);
    TaskResponseDTO updateTask(UUID id, TaskRequestDTO dto);
    TaskResponseDTO updateTaskStatus(UUID id, TaskStatusUpdateDTO dto);
    SubTaskResponseDTO toggleSubTask(UUID subTaskId);
    void deleteTask(UUID id);
}