package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.time.Instant;

import io.github.bucheapp.projectmanagementsystem.models.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
	private String name;
	private String iconUrl;
	private String displayId;
	private Instant createAt;

	public UserResponse(User user) {
		this.name = user.getName();
		this.iconUrl = user.getIconUrl();
		this.displayId = user.getDisplayId();
		this.createAt = user.getCreateAt();
	}
}
