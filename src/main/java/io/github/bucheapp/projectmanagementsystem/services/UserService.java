package io.github.bucheapp.projectmanagementsystem.services;

import java.util.List;

import io.github.bucheapp.projectmanagementsystem.dto.request.UserRequest;
import io.github.bucheapp.projectmanagementsystem.models.User;

public interface UserService {
	public User get(long id);
	public User get(String displayId);
	public List<User> getAll();
	
	public void create(UserRequest userRequest);
	public void update(UserRequest userRequest);
	
	public void delete(long id);
	public void delete(String displayId);
}
