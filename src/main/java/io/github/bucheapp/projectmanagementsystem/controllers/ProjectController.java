package io.github.bucheapp.projectmanagementsystem.controllers;

import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.bucheapp.projectmanagementsystem.dto.request.ProjectRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateProjectRequest;
import io.github.bucheapp.projectmanagementsystem.dto.response.ProjectInfoResponse;
import io.github.bucheapp.projectmanagementsystem.dto.response.ProjectResponse;
import io.github.bucheapp.projectmanagementsystem.dto.response.ProjectResponses;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.services.ProjectService;

@RestController
@RequestMapping("api/projects")
public class ProjectController {
	final ProjectService projectService;

	ProjectController(ProjectService projectService) {
		this.projectService = projectService;
	}
	
	@GetMapping
	public ResponseEntity<ProjectResponses> getAll(@PathVariable String projectDisplayId) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		Set<Project> projects =  projectService.getAll(userId,projectDisplayId);
		ProjectResponses projectResponses = new ProjectResponses(projects);
		return ResponseEntity.ok(projectResponses);
	}
	
	@GetMapping("{projectDisplayId}")
	public ResponseEntity<ProjectResponse> getProject(@PathVariable String projectDisplayId) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		Project project = projectService.get(userId,projectDisplayId);
		ProjectResponse projectResponse = new ProjectResponse(project);
		return ResponseEntity.ok(projectResponse);
	}
	
	@GetMapping("{projectDisplayId}/info")
	public ResponseEntity<ProjectInfoResponse> getProjectInfo(
			@PathVariable String projectDisplayId
			) {
		return ResponseEntity.ok(projectService.getProjectInfo(projectDisplayId));
	}
	
	@PostMapping
	public ResponseEntity<ProjectResponse> createProject(@RequestBody ProjectRequest projectRequest) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		Project project = projectService.create(userId,projectRequest);
		ProjectResponse projectResponse = new ProjectResponse(project);
		return ResponseEntity.ok(projectResponse);
	}
	
	@PutMapping("{projectDisplayId}")
	public ResponseEntity<Void> updateProject(
			@PathVariable String projectDisplayId,
			@RequestBody UpdateProjectRequest updatePtojectRequest) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		projectService.update(userId,projectDisplayId, updatePtojectRequest);
		
		return ResponseEntity.ok().build();
	}
	
	@DeleteMapping("{projectDisplayId}")
	public ResponseEntity<Void> deleteProject(@PathVariable String projectDisplayId) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		projectService.delete(userId,projectDisplayId);
		return ResponseEntity.ok().build();
	}
}
