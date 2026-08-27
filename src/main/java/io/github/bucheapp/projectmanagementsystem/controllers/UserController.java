package io.github.bucheapp.projectmanagementsystem.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.bucheapp.projectmanagementsystem.dto.request.UpdatePasswordRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateUserRequest;
import io.github.bucheapp.projectmanagementsystem.dto.response.UserResponse;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.services.UserService;

@RestController
@RequestMapping("api/users")
public class UserController {
	private final UserService userService;

	UserController(UserService userService) {
		this.userService = userService;
	}
    
	@GetMapping("{userDisplayId}")
	public ResponseEntity<UserResponse> getUser(@PathVariable String userDisplayId) {
		User user = userService.get(userDisplayId);
		UserResponse userResponse = new UserResponse(user);

		return ResponseEntity.ok(userResponse);
	}

	@PutMapping("{userDisplayId}")
	public ResponseEntity<UserResponse> updateUser(
		@PathVariable String userDisplayId,
		@RequestBody UpdateUserRequest updateUserRequest
	) {
		User user = userService.update(userDisplayId,updateUserRequest);

		UserResponse userResponse = new UserResponse(user);
		
		return ResponseEntity.ok(userResponse);
	}

	@PatchMapping("{userDisplayId}")
	public ResponseEntity<UserResponse> updatePassword(
		@PathVariable String userDisplayId,
		@RequestBody UpdatePasswordRequest updatePasswordRequest
	) {
		User user = userService.updatePassword(userDisplayId,updatePasswordRequest);

		UserResponse userResponse = new UserResponse(user);
		
		return ResponseEntity.ok(userResponse);
	}

	@DeleteMapping("{userDisplayId}")
	public ResponseEntity<Void> deleteUser(@PathVariable String userDisplayId) {
		userService.delete(userDisplayId);
		return ResponseEntity.ok().build();
	}
}
