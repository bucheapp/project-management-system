package io.github.bucheapp.projectmanagementsystem.controllers;

import java.util.HashSet;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.bucheapp.projectmanagementsystem.dto.request.SearchRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateUserRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateUserStateRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UserRequest;
import io.github.bucheapp.projectmanagementsystem.dto.response.ProjectResponses;
import io.github.bucheapp.projectmanagementsystem.dto.response.UserResponse;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.services.UserService;

@RestController
@RequestMapping("api/users")
public class UserController {
	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("me")
	public ResponseEntity<UserResponse> getMe() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();

		User user = userService.get(userId);
		UserResponse userResponse = new UserResponse(user);

		return ResponseEntity.ok(userResponse);
	}

	@GetMapping("{userDisplayId}")
	public ResponseEntity<UserResponse> getUser(@PathVariable String userDisplayId) {
		User user = userService.get(userDisplayId);
		UserResponse userResponse = new UserResponse(user);

		return ResponseEntity.ok(userResponse);
	}
	
	@GetMapping("me/projects")
	public ResponseEntity<ProjectResponses> getAllProjects(
			@ModelAttribute SearchRequest searchRequest
			) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		Set<Project> projects = new HashSet<>(userService.getAllProjects(userId, searchRequest).toSet());
		ProjectResponses projectResponses = new ProjectResponses(projects);
		
		return ResponseEntity.ok(projectResponses);
	}
	
	@PostMapping
	public ResponseEntity<UserResponse> createUser(
			@ModelAttribute UserRequest userRequest
			) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		User user = userService.create(userId, userRequest);
		UserResponse userResponse = new UserResponse(user);
		
		return ResponseEntity.ok(userResponse);
	}

	@PutMapping("me")
	public ResponseEntity<Void> updateMe(
		@ModelAttribute UpdateUserRequest updateUserRequest
	) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();

		userService.update(userId, updateUserRequest);

		return ResponseEntity.ok().build();
	}

	@PutMapping("{userDisplayId}")
	public ResponseEntity<Void> updateUser(
			@PathVariable String userDisplayId,
			@RequestBody UpdateUserRequest updateUserRequest
	) {
		userService.update(userDisplayId, updateUserRequest);
		return ResponseEntity.ok().build();
	}

	@PatchMapping("{userDisplayId}/state")
	public ResponseEntity<Void> updateUserState(
			@PathVariable String userDisplayId,
			@RequestBody UpdateUserStateRequest updateUserStateRequest
	) {
		userService.updateState(userDisplayId, updateUserStateRequest);

		return ResponseEntity.ok().build();
	}

	@DeleteMapping("me")
	public ResponseEntity<Void> deleteMe() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();

		userService.delete(userId);
		return ResponseEntity.ok().build();
	}

	@DeleteMapping("{userDisplayId}")
	public ResponseEntity<Void> deleteUser(@PathVariable String userDisplayId) {
		userService.delete(userDisplayId);
		return ResponseEntity.ok().build();
	}
}
