package io.github.bucheapp.projectmanagementsystem.services;

import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.dto.request.UpdatePasswordRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateUserRequest;
import io.github.bucheapp.projectmanagementsystem.models.User;

public interface UserService {
	public User get(String userDisplayId);
	public Set<User> getAll();

	public void update(String userDisplayId,UpdateUserRequest updateUserRequest);
	public User updatePassword(String userDisplayId,UpdatePasswordRequest updatePasswordRequest);
	
	public void delete(String userDisplayId);
}
