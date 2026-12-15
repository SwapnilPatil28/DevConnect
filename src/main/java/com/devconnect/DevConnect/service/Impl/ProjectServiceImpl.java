package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponseDTO> getProjectById(Long id) {
        return projectRepository.findById(id).map(ProjectResponseDTO::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findDistinctByTechStackSkillName(skill).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        if (!developerRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        return projectRepository.findDistinctByDeveloperId(id).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        requireProjectFields(request.getProjectTitle(), request.getDescription(), request.getOwnerId());
        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setOwner(findDeveloper(request.getOwnerId()));
        project.setTechStack(resolveSkills(request.getTechStackSkillIds()));
        project.setGithubUrl(request.getGithubUrl());
        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    @Transactional
    public Optional<ProjectResponseDTO> replaceProject(Long id, UpdateProjectRequestDTO request) {
        Optional<Project> foundProject = projectRepository.findById(id);
        if (foundProject.isEmpty()) {
            return Optional.empty();
        }
        requireProjectFields(request.getProjectTitle(), request.getDescription(), request.getOwnerId());

        Project project = foundProject.get();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setOwner(findDeveloper(request.getOwnerId()));
        project.setTechStack(resolveSkills(request.getTechStackSkillIds()));
        project.setGithubUrl(request.getGithubUrl());
        return Optional.of(ProjectResponseDTO.from(projectRepository.save(project)));
    }

    @Override
    @Transactional
    public Optional<ProjectResponseDTO> updateProject(Long id, PatchProjectRequestDTO request) {
        Optional<Project> foundProject = projectRepository.findById(id);
        if (foundProject.isEmpty()) {
            return Optional.empty();
        }

        Project project = foundProject.get();
        if (request.getProjectTitle() != null) project.setProjectTitle(request.getProjectTitle());
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getOwnerId() != null) project.setOwner(findDeveloper(request.getOwnerId()));
        if (request.getTechStackSkillIds() != null) {
            project.setTechStack(resolveSkills(request.getTechStackSkillIds()));
        }
        if (request.getGithubUrl() != null) project.setGithubUrl(request.getGithubUrl());
        return Optional.of(ProjectResponseDTO.from(projectRepository.save(project)));
    }

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner developer not found"));
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        if (skillIds.stream().anyMatch(skillId -> skillId == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill IDs cannot contain null");
        }

        List<Long> distinctIds = new ArrayList<>(new LinkedHashSet<>(skillIds));
        List<Skill> skills = skillRepository.findAllById(distinctIds);
        if (skills.size() != distinctIds.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more skills were not found");
        }
        return skills;
    }

    private void requireProjectFields(String title, String description, Long ownerId) {
        if (title == null || title.isBlank() || description == null || description.isBlank() || ownerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "projectTitle, description, and ownerId are required");
        }
    }
}
