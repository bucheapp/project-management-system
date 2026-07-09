package io.github.bucheapp.projectmanagementsystem.controllers;

import org.springframework.beans.factory.annotation.Autowired;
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
	@Autowired
	private UserService userService;
    
	@GetMapping("{displayId}")
	public ResponseEntity<UserResponse> getUser(@PathVariable String displayId) {
		User user = userService.get(displayId);
		UserResponse userResponse = new UserResponse(user);

		return ResponseEntity.ok(userResponse);
	}

	@PutMapping("me")
	public ResponseEntity<UserResponse> updateUser(
		@RequestBody UpdateUserRequest updateUserRequest
	) {
		User user = userService.update(updateUserRequest);

		UserResponse userResponse = new UserResponse(user);
		
		return ResponseEntity.ok(userResponse);
	}

	@PatchMapping("me")
	public ResponseEntity<UserResponse> updatePassword(
		@RequestBody UpdatePasswordRequest updatePasswordRequest
	) {
		User user = userService.updatePassword(updatePasswordRequest);

		UserResponse userResponse = new UserResponse(user);
		
		return ResponseEntity.ok(userResponse);
	}

	@DeleteMapping("{displayId}")
	public ResponseEntity<Void> deleteUser(@PathVariable String displayId) {
		userService.delete(displayId);
		return ResponseEntity.ok().build();
	}
}
