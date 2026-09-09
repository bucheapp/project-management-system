package io.github.bucheapp.projectmanagementsystem.controllers;

import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.bucheapp.projectmanagementsystem.dto.request.GrantProjectPermissionRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.RevokeProjectPermissionRequest;
import io.github.bucheapp.projectmanagementsystem.dto.response.ProjectPermissionResponses;
import io.github.bucheapp.projectmanagementsystem.services.ProjectPermissionService;

@RestController
@RequestMapping("api/projects/{projectDisplayId}/members/{memberDisplayId}/permissions")
public class ProjectPermissionController {
	ProjectPermissionService projectPermissionService;
	
	public ProjectPermissionController(ProjectPermissionService projectPermissionService) {
		this.projectPermissionService = projectPermissionService;
	}
	
	@GetMapping
	public ResponseEntity<ProjectPermissionResponses> getAll(
			@PathVariable String projectDisplayId,
			@PathVariable String memberDisplayId
			) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		Set<String> projectPermissions = projectPermissionService.getAll(userId,memberDisplayId, projectDisplayId);
		ProjectPermissionResponses projectPermissionResposes = new ProjectPermissionResponses(projectPermissions);
		
		return ResponseEntity.ok(projectPermissionResposes);
	}
	
	@PatchMapping("/grant")
	public ResponseEntity<Void> grant(
			@PathVariable String projectDisplayId,
			@PathVariable String memberDisplayId,
			@RequestBody GrantProjectPermissionRequest grantProjectPermissionRequest) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		projectPermissionService.grant(userId, memberDisplayId, projectDisplayId, grantProjectPermissionRequest);
		
		return ResponseEntity.ok().build();
	}
	
	@PatchMapping("/revoke")
	public ResponseEntity<Void> revoke(
			@PathVariable String projectDisplayId,
			@PathVariable String memberDisplayId,
			@RequestBody RevokeProjectPermissionRequest revokeProjectPermissionRequest) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		projectPermissionService.revoke(userId, memberDisplayId, projectDisplayId, revokeProjectPermissionRequest);
		
		return ResponseEntity.ok().build();
	}
}
