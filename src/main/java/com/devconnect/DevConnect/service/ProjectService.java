package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;
import java.util.Optional;

public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    Optional<ProjectResponseDTO> getProjectById(Long id);

    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    List<ProjectResponseDTO> getProjectsByDeveloperId(Long id);

    ProjectResponseDTO createProject(CreateProjectRequestDTO request);

    Optional<ProjectResponseDTO> replaceProject(Long id, UpdateProjectRequestDTO request);

    Optional<ProjectResponseDTO> updateProject(Long id, PatchProjectRequestDTO request);
}
