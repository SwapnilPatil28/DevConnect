package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.SkillResponseDTO;
import com.devconnect.DevConnect.model.Project;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponseDTO(
        Long projectId,
        String projectTitle,
        String description,
        Long ownerId,
        List<SkillResponseDTO> techStack,
        String githubUrl,
        LocalDateTime createdAt) {

    public static ProjectResponseDTO from(Project project) {
        List<SkillResponseDTO> skills = project.getTechStack() == null
                ? List.of()
                : project.getTechStack().stream()
                .map(SkillResponseDTO::from)
                .sorted(java.util.Comparator.comparing(SkillResponseDTO::name))
                .toList();
        return new ProjectResponseDTO(
                project.getProjectId(),
                project.getProjectTitle(),
                project.getDescription(),
                project.getOwner().getDeveloperId(),
                skills,
                project.getGithubUrl(),
                project.getCreatedAt());
    }
}
