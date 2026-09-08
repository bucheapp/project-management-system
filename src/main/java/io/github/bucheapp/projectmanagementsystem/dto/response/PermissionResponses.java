package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.HashSet;
import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Permission;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PermissionResponses {
	Set<PermissionResponse> permissions = new HashSet<>();
	
	public PermissionResponses(Set<Permission> permissions) {
		for(Permission permission : permissions) {
			this.permissions.add(new PermissionResponse(permission));
		}
	}
}
