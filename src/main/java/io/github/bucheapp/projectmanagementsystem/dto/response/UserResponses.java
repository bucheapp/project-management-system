package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.User;

public class UserResponses {
	Set<UserResponse> users;
	
	public UserResponses(Set<User> users) {
		for(User user : users) {
			this.users.add(new UserResponse(user));
		}
	}
}
