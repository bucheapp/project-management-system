package io.github.bucheapp.projectmanagementsystem.services;

import java.util.Set;

import org.springframework.data.domain.Page;

import io.github.bucheapp.projectmanagementsystem.dto.request.SearchRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateUserRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateUserStateRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UserRequest;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.models.User;

public interface UserService {
	public User get(long userId);
	public User get(String userDisplayId);

	public Set<User> getAll();
	
	public Page<Project> getAllProjects(long userId,SearchRequest searchRequest);
	
	public User create(long userId,UserRequest userRequest);

	public void update(long userId,UpdateUserRequest updateUserRequest);
	public void update(String userDisplayId,UpdateUserRequest updateUserRequest);
	public void updateState(String userDisplayId,UpdateUserStateRequest updateUserStateRequest);
	
	public void delete(long userId);
	public void delete(String userDisplayId);
}
