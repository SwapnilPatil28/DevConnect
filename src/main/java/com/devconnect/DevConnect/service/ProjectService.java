package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Project;

import java.util.List;

public interface ProjectService {

    List<Project> getAllProjects();

    Project getProjectById(Long projectId);

    List<Project> getProjectsBySkill(String skill);

    List<Project> getAllProjectsForDeveloper(Long developerId);

    Project createProject(Project newProject);

    Project updateProject(Long projectId, Project project);

}
