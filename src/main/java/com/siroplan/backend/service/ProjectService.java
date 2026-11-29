package com.siroplan.backend.service;

import com.siroplan.backend.dto.ProjectRequestDTO;
import com.siroplan.backend.dto.ProjectResponseDTO;

import java.util.List;
import java.util.UUID;

public interface ProjectService {
    List<ProjectResponseDTO> getAllProjects();
    ProjectResponseDTO getProjectById(UUID id);
    ProjectResponseDTO createProject(ProjectRequestDTO dto);
    ProjectResponseDTO updateProject(UUID id, ProjectRequestDTO dto);
    void deleteProject(UUID id);
}