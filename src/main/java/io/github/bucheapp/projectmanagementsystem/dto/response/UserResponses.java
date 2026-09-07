package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.HashSet;
import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.User;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserResponses {
	Set<UserResponse> users = new HashSet<>();
	
	public UserResponses(Set<User> users) {
		for(User user : users) {
			this.users.add(new UserResponse(user));
		}
	}
}
