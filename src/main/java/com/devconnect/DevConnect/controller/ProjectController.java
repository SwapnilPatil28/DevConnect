package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/v1/projects")
@RestController
public class ProjectController {

    ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<Project> getAllProjects() {
        return projectService.getAllProjects();
    }

    @GetMapping("/{id}")
    public Project getProjectById(@PathVariable Long id) {
        return projectService.getProjectById(id);
    }

    @GetMapping("/search")
    public List<Project> getProjectsBySkill(
            @RequestParam String skill) {

        return projectService.getProjectsBySkill(skill);
    }

    @GetMapping("/developer/{developerId}")
    public List<Project> getAllProjectsForDeveloper(@PathVariable Long developerId) {
        return projectService.getAllProjectsForDeveloper(developerId);
    }

    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody Project project) {

        Project newProject = projectService.createProject(project);

        return ResponseEntity.status(HttpStatus.CREATED).body(newProject);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Project> updateProject(@PathVariable Long id, @RequestBody Project project) {

        Project updatedProject = projectService.updateProject(id, project);

        return ResponseEntity.status(HttpStatus.OK).body(updatedProject);
    }
}
