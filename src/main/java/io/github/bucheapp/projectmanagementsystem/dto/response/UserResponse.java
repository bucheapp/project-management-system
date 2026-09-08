package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.time.Instant;

import io.github.bucheapp.projectmanagementsystem.models.User;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserResponse {
	private String name;
	private String displayId;
	private String displayName;
	private String iconUrl;
	private PermissionResponses permissions;
	private Instant createdAt;
	private Instant updatedAt;

	public UserResponse(User user) {
		this.name = user.getName();
		this.iconUrl = user.getIconUrl();
		this.displayId = user.getDisplayId();
		this.displayName = user.getDisplayName();
		this.permissions = new PermissionResponses(user.getAllPermissions());
		this.createdAt = user.getCreatedAt();
		this.updatedAt = user.getUpdatedAt();
	}
}
