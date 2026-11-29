package com.siroplan.backend.service.impl;

import com.siroplan.backend.dto.ProjectRequestDTO;
import com.siroplan.backend.dto.ProjectResponseDTO;
import com.siroplan.backend.exception.ResourceNotFoundException;
import com.siroplan.backend.model.Project;
import com.siroplan.backend.repository.ProjectRepository;
import com.siroplan.backend.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        List<Project> projects = projectRepository.findAll();
        List<ProjectResponseDTO> response = new ArrayList<>();

        for (Project project : projects) {
            response.add(toResponseDTO(project));
        }
        return response;
    }

    @Override
    public ProjectResponseDTO getProjectById(UUID id) {
        Project project = findProjectOrThrow(id);
        return toResponseDTO(project);
    }

    @Override
    public ProjectResponseDTO createProject(ProjectRequestDTO dto) {
        Project project = toEntity(dto);
        Project savedProject = projectRepository.save(project);
        return toResponseDTO(savedProject);
    }

    @Override
    public ProjectResponseDTO updateProject(UUID id, ProjectRequestDTO dto) {
        Project project = findProjectOrThrow(id);
        project.setTitle(dto.getTitle().trim());

        Project updatedProject = projectRepository.save(project);
        return toResponseDTO(updatedProject);
    }

    @Override
    public void deleteProject(UUID id) {
        Project project = findProjectOrThrow(id);
        projectRepository.delete(project);
    }

    private Project findProjectOrThrow(UUID id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
    }

    private Project toEntity(ProjectRequestDTO dto) {
        return Project.builder()
                .title(dto.getTitle().trim())
                .build();
    }

    private ProjectResponseDTO toResponseDTO(Project project) {
        return ProjectResponseDTO.builder()
                .id(project.getId())
                .title(project.getTitle())
                .createdAt(project.getCreatedAt())
                .build();
    }
}