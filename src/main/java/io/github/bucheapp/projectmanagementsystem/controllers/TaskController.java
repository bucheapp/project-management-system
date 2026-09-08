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

import io.github.bucheapp.projectmanagementsystem.dto.request.SearchTaskRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.TaskRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateTaskProgressRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateTaskRequest;
import io.github.bucheapp.projectmanagementsystem.dto.response.TaskResponse;
import io.github.bucheapp.projectmanagementsystem.dto.response.TaskResponses;
import io.github.bucheapp.projectmanagementsystem.models.Task;
import io.github.bucheapp.projectmanagementsystem.services.TaskService;

@RestController
@RequestMapping("api/projects/{projectDisplayId}/tasks")
public class TaskController {
	final TaskService taskService;

	TaskController(TaskService taskService) {
		this.taskService = taskService;
	}

	@GetMapping
	public ResponseEntity<TaskResponses> getAll(
			@PathVariable String projectDisplayId,
			@ModelAttribute SearchTaskRequest searchTaskRequest
			) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();

		Set<Task> tasks = new HashSet<>(taskService.getAll(userId,projectDisplayId,searchTaskRequest).getContent());
		TaskResponses taskResponses = new TaskResponses(tasks);

		return ResponseEntity.ok(taskResponses);
	}

	@GetMapping("{taskDisplayId}")
	public ResponseEntity<TaskResponse> getTask(
			@PathVariable String projectDisplayId,
			@PathVariable String taskDisplayId) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();

		Task task = taskService.get(userId,projectDisplayId,taskDisplayId);
		TaskResponse taskResponse = new TaskResponse(task);

		return ResponseEntity.ok(taskResponse);
	}

	@PostMapping
	public ResponseEntity<TaskResponse> createTask(
			@PathVariable String projectDisplayId,
			@RequestBody TaskRequest taskRequest) {

		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		Task task = taskService.create(
				userId,
				projectDisplayId,
				taskRequest
		);

		TaskResponse taskResponse = new TaskResponse(task);

		return ResponseEntity.ok(taskResponse);
	}

	@PutMapping("{taskDisplayId}")
	public ResponseEntity<Void> updateTask(
			@PathVariable String projectDisplayId,
			@PathVariable String taskDisplayId,
			@RequestBody UpdateTaskRequest updateTaskRequest) {

		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		taskService.update(
				userId,
				projectDisplayId,
				taskDisplayId,
				updateTaskRequest
		);

		return ResponseEntity.ok().build();
	}
	
	@PatchMapping("{taskDisplayId}/progress")
	public ResponseEntity<Void> updateTaskProgress(
			@PathVariable String projectDisplayId,
			@PathVariable String taskDisplayId,
			@RequestBody UpdateTaskProgressRequest updateTaskProgressRequest) {

		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		taskService.updateProgress(
				userId,
				projectDisplayId,
				taskDisplayId,
				updateTaskProgressRequest
		);

		return ResponseEntity.ok().build();
	}

	@DeleteMapping("{taskDisplayId}")
	public ResponseEntity<Void> deleteTask(
			@PathVariable String projectDisplayId,
			@PathVariable String taskDisplayId) {

		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		taskService.delete(
				userId,
				projectDisplayId,
				taskDisplayId
		);

		return ResponseEntity.ok().build();
	}
}