package io.github.bucheapp.projectmanagementsystem.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
	public ResponseEntity<Void> updateUser(
		@PathVariable String userDisplayId,
		@RequestBody UpdateUserRequest updateUserRequest
	) {
		userService.update(userDisplayId,updateUserRequest);
		return ResponseEntity.ok().build();
	}
	
	@DeleteMapping("{userDisplayId}")
	public ResponseEntity<Void> deleteUser(@PathVariable String userDisplayId) {
		userService.delete(userDisplayId);
		return ResponseEntity.ok().build();
	}
}
