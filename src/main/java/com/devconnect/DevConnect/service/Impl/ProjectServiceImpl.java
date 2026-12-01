package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProjectServiceImpl implements ProjectService {

    // ─── In-Memory Storage ────────────────────────────────────────
    // ConcurrentHashMap is thread-safe — safe for concurrent requests
    // AtomicLong is thread-safe for ID generation
    // WARNING: All data is lost when the server restarts!
    private final Map<Long, Project> projectStore = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong(1);

    @Override
    public List<Project> getAllProjects() {
        return new ArrayList<>(projectStore.values());
    }

    @Override
    public Project getProjectById(Long projectId) {
        if (!projectStore.containsKey(projectId)) {
            return new Project();
        }

        return projectStore.get(projectId);
    }

    @Override
    public List<Project> getProjectsBySkill(String skill) {

        List<Project> projectsWithSkill = new ArrayList<>();

        for (Project project : projectStore.values()) {
            if (project.getSkills() != null && project.getSkills().contains(skill)) {
                projectsWithSkill.add(project);
            }
        }
        return projectsWithSkill;

    }

    @Override
    public List<Project> getAllProjectsForDeveloper(Long developerId) {

        List<Project> developerProjects = new ArrayList<>();

        for (Project project : projectStore.values()) {
            if (developerId.equals(project.getDeveloperId())) {
                developerProjects.add(project);
            }
        }
        return developerProjects;

    }

    @Override
    public Project createProject(Project newProject) {

        newProject.setId(counter.getAndIncrement());
        projectStore.put(newProject.getId(), newProject);

        return newProject;
    }

    @Override
    public Project updateProject(Long projectId, Project project) {

        if (!projectStore.containsKey(projectId)) {
            return new Project();
        }

        project.setId(projectId);
        projectStore.put(projectId, project);

        return project;
    }
}
