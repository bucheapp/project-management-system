package io.github.bucheapp.projectmanagementsystem.services;

import java.util.List;

import io.github.bucheapp.projectmanagementsystem.dto.request.UpdatePasswordRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateUserRequest;
import io.github.bucheapp.projectmanagementsystem.models.User;

public interface UserService {
	public User get(long id);
	public User get(String displayId);
	public List<User> getAll();

	public User update(UpdateUserRequest updateUserRequest);
	public User updatePassword(UpdatePasswordRequest updatePasswordRequest);
	
	public void delete(long id);
	public void delete(String displayId);
}
