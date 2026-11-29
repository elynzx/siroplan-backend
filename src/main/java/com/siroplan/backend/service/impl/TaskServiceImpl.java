package com.siroplan.backend.service.impl;

import com.siroplan.backend.dto.*;
import com.siroplan.backend.exception.ResourceNotFoundException;
import com.siroplan.backend.model.Project;
import com.siroplan.backend.model.SubTask;
import com.siroplan.backend.model.Task;
import com.siroplan.backend.model.TaskStatus;
import com.siroplan.backend.repository.ProjectRepository;
import com.siroplan.backend.repository.SubTaskRepository;
import com.siroplan.backend.repository.TaskRepository;
import com.siroplan.backend.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final SubTaskRepository subTaskRepository;

    @Override
    public List<TaskResponseDTO> getAllTasks() {
        List<Task> tasks = taskRepository.findAll();
        List<TaskResponseDTO> response = new ArrayList<>();

        for (Task task : tasks) {
            response.add(toResponseDTO(task));
        }
        return response;
    }

    @Override
    public TaskResponseDTO getTaskById(UUID id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return toResponseDTO(task);
    }

    @Override
    public TaskResponseDTO createTask(TaskRequestDTO dto) {
        Project project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + dto.getProjectId()));

        Task task = toEntity(dto, project);

        if (dto.getSubTasks() != null) {
            for (SubTaskRequestDTO stDto : dto.getSubTasks()) {
                task.getSubTasks().add(toSubTaskEntity(stDto, task));
            }
        }

        Task savedTask = taskRepository.save(task);
        return toResponseDTO(savedTask);
    }

    @Override
    public TaskResponseDTO updateTask(UUID id, TaskRequestDTO dto) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        Project project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + dto.getProjectId()));

        task.setTitle(dto.getTitle().trim());
        task.setDescription(dto.getDescription().trim());
        task.setAssignee(dto.getAssignee().trim());
        task.setDeadline(dto.getDeadline());
        task.setPriority(dto.getPriority());
        if (dto.getStatus() != null) {
            task.setStatus(dto.getStatus());
        }
        task.setProject(project);

        task.getSubTasks().clear();
        if (dto.getSubTasks() != null) {
            for (SubTaskRequestDTO stDto : dto.getSubTasks()) {
                task.getSubTasks().add(toSubTaskEntity(stDto, task));
            }
        }

        Task updatedTask = taskRepository.save(task);
        return toResponseDTO(updatedTask);
    }

    @Override
    public TaskResponseDTO updateTaskStatus(UUID id, TaskStatusUpdateDTO dto) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        task.setStatus(dto.getStatus());
        Task updatedTask = taskRepository.save(task);
        return toResponseDTO(updatedTask);
    }

    @Override
    public SubTaskResponseDTO toggleSubTask(UUID subTaskId) {
        SubTask subTask = subTaskRepository.findById(subTaskId)
                .orElseThrow(() -> new ResourceNotFoundException("SubTask not found with id: " + subTaskId));

        subTask.setCompleted(!subTask.isCompleted());
        SubTask updatedSubTask = subTaskRepository.save(subTask);

        return SubTaskResponseDTO.builder()
                .id(updatedSubTask.getId())
                .description(updatedSubTask.getDescription())
                .completed(updatedSubTask.isCompleted())
                .build();
    }

    @Override
    public void deleteTask(UUID id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        taskRepository.delete(task);
    }

    private Task toEntity(TaskRequestDTO dto, Project project) {
        return Task.builder()
                .title(dto.getTitle().trim())
                .description(dto.getDescription().trim())
                .assignee(dto.getAssignee().trim())
                .deadline(dto.getDeadline())
                .priority(dto.getPriority())
                .status(dto.getStatus() != null ? dto.getStatus() : TaskStatus.TO_DO)
                .project(project)
                .subTasks(new ArrayList<>())
                .build();
    }

    private SubTask toSubTaskEntity(SubTaskRequestDTO dto, Task task) {
        return SubTask.builder()
                .description(dto.getDescription().trim())
                .completed(dto.isCompleted())
                .task(task)
                .build();
    }

    private TaskResponseDTO toResponseDTO(Task task) {
        List<SubTaskResponseDTO> subTaskDTOs = new ArrayList<>();

        for (SubTask st : task.getSubTasks()) {
            subTaskDTOs.add(SubTaskResponseDTO.builder()
                    .id(st.getId())
                    .description(st.getDescription())
                    .completed(st.isCompleted())
                    .build());
        }

        return TaskResponseDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .projectId(task.getProject().getId())
                .assignee(task.getAssignee())
                .deadline(task.getDeadline())
                .priority(task.getPriority())
                .status(task.getStatus())
                .subTasks(subTaskDTOs)
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}