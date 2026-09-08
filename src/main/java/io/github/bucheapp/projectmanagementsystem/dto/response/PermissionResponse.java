package io.github.bucheapp.projectmanagementsystem.dto.response;

import io.github.bucheapp.projectmanagementsystem.models.Permission;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PermissionResponse {
	String name;
	public PermissionResponse(Permission permission) {
		this.name = permission.getName();
	}
}
