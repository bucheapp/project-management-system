package io.github.bucheapp.projectmanagementsystem.services;

import java.util.List;

import io.github.bucheapp.projectmanagementsystem.dto.request.UpdatePasswordRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateUserRequest;
import io.github.bucheapp.projectmanagementsystem.models.User;

public interface UserService {
	public User get(String userDisplayId);
	public List<User> getAll();

	public User update(String userDisplayId,UpdateUserRequest updateUserRequest);
	public User updatePassword(String userDisplayId,UpdatePasswordRequest updatePasswordRequest);
	
	public void delete(String userDisplayId);
}
